package com.newcrisp.chat;

import com.newcrisp.chat.ChatModels.Outbox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * 真实 Redis 跨实例广播与分布式锁互斥实验测试。
 * 通过 -Dnewcrisp.redis.live-test=true 启动（需本地 127.0.0.1:6379 Redis）。
 */
@EnabledIfSystemProperty(named = "newcrisp.redis.live-test", matches = "true")
class RedisClusterLiveIntegrationTest {

    @Test
    @SuppressWarnings("unchecked")
    void twoInstancesReceiveBroadcastAndRespectDispatchLock() throws Exception {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(
                System.getProperty("newcrisp.redis.host", "127.0.0.1"),
                Integer.getInteger("newcrisp.redis.port", 6379));
        String password = System.getProperty("newcrisp.redis.password", "");
        if (!password.isBlank()) {
            config.setPassword(password);
        }
        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        factory.afterPropertiesSet();

        StringRedisTemplate redis = new StringRedisTemplate(factory);
        redis.afterPropertiesSet();

        CountDownLatch delivered = new CountDownLatch(2);
        ChatWebSocket wsA = mock(ChatWebSocket.class);
        ChatWebSocket wsB = mock(ChatWebSocket.class);
        doAnswer(inv -> { delivered.countDown(); return null; }).when(wsA).deliverOutboxLocally(any());
        doAnswer(inv -> { delivered.countDown(); return null; }).when(wsB).deliverOutboxLocally(any());

        ObjectProvider<ChatWebSocket> provA = mock(ObjectProvider.class);
        ObjectProvider<ChatWebSocket> provB = mock(ObjectProvider.class);
        when(provA.getIfAvailable()).thenReturn(wsA);
        when(provB.getIfAvailable()).thenReturn(wsB);

        String channel = "newcrisp:chat:lab:" + System.currentTimeMillis();
        ObjectMapper mapper = new ObjectMapper();
        RedisChatClusterBus busA = new RedisChatClusterBus(redis, mapper, provA, channel);
        RedisChatClusterBus busB = new RedisChatClusterBus(redis, mapper, provB, channel);

        var containerA = busA.chatRedisListenerContainer(factory);
        var containerB = busB.chatRedisListenerContainer(factory);
        containerA.afterPropertiesSet();
        containerB.afterPropertiesSet();
        containerA.start();
        containerB.start();

        try {
            Thread.sleep(300);
            Outbox event = new Outbox(99L, 1L, "00000000-0000-0000-0000-000000000099", 1L, 0, null);
            busA.broadcastOutbox(event);
            assertThat(delivered.await(5, TimeUnit.SECONDS)).isTrue();

            String lockKey = "newcrisp:lab:lock:" + System.currentTimeMillis();
            assertThat(busA.tryAcquireDispatchLock(lockKey, Duration.ofSeconds(5))).isTrue();
            assertThat(busB.tryAcquireDispatchLock(lockKey, Duration.ofSeconds(5))).isFalse();
            busA.releaseDispatchLock(lockKey);
            assertThat(busB.tryAcquireDispatchLock(lockKey, Duration.ofSeconds(5))).isTrue();
            busB.releaseDispatchLock(lockKey);
        } finally {
            containerA.stop();
            containerB.stop();
            factory.destroy();
        }
    }
}
