package com.newcrisp.chat;

import com.newcrisp.chat.ChatModels.Outbox;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(prefix = "newcrisp.cluster.redis", name = "enabled", havingValue = "true")
class RedisChatClusterBus implements ChatClusterBus, MessageListener {

    private static final Logger log = LoggerFactory.getLogger(RedisChatClusterBus.class);
    private static final DefaultRedisScript<Long> RELEASE_LOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class
    );

    private final StringRedisTemplate redis;
    private final ObjectMapper json;
    private final ObjectProvider<ChatWebSocket> webSocketProvider;
    private final String channel;
    private final String instanceId = UUID.randomUUID().toString();

    RedisChatClusterBus(
            StringRedisTemplate redis,
            ObjectMapper json,
            ObjectProvider<ChatWebSocket> webSocketProvider,
            @Value("${newcrisp.cluster.redis.channel:newcrisp:chat:events}") String channel) {
        this.redis = redis;
        this.json = json;
        this.webSocketProvider = webSocketProvider;
        this.channel = channel;
    }

    @Bean
    RedisMessageListenerContainer chatRedisListenerContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(this, new ChannelTopic(channel));
        return container;
    }

    @Override
    public void broadcastOutbox(Outbox event) {
        publish(new ClusterFrame("OUTBOX", event, 0L, null, null, null, false));
    }

    @Override
    public void broadcastTyping(long tenantId, String conversationId, String sender, String customerId, boolean active) {
        publish(new ClusterFrame("TYPING", null, tenantId, conversationId, sender, customerId, active));
    }

    @Override
    public void broadcastPresence(long tenantId) {
        publish(new ClusterFrame("PRESENCE", null, tenantId, null, null, null, false));
    }

    @Override
    public boolean tryAcquireDispatchLock(String lockKey, Duration ttl) {
        Boolean acquired = redis.opsForValue().setIfAbsent(lockKey, instanceId, ttl);
        return Boolean.TRUE.equals(acquired);
    }

    @Override
    public void releaseDispatchLock(String lockKey) {
        redis.execute(RELEASE_LOCK_SCRIPT, List.of(lockKey), instanceId);
    }

    private void publish(ClusterFrame frame) {
        redis.convertAndSend(channel, json.writeValueAsString(frame));
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        ChatWebSocket ws = webSocketProvider.getIfAvailable();
        if (ws == null) {
            return;
        }
        String raw = new String(message.getBody(), StandardCharsets.UTF_8);
        try {
            ClusterFrame frame = json.readValue(raw, ClusterFrame.class);
            switch (frame.kind()) {
                case "OUTBOX" -> ws.deliverOutboxLocally(frame.outbox());
                case "TYPING" -> ws.deliverTypingLocally(
                        frame.tenantId(), frame.conversationId(), frame.sender(), frame.customerId(), frame.active());
                case "PRESENCE" -> ws.deliverPresenceLocally(frame.tenantId());
                default -> log.warn("Unknown Redis cluster frame kind: {}", frame.kind());
            }
        } catch (RuntimeException ex) {
            log.warn("Failed to process Redis cluster frame", ex);
        }
    }

    record ClusterFrame(
            String kind,
            Outbox outbox,
            long tenantId,
            String conversationId,
            String sender,
            String customerId,
            boolean active) {}
}
