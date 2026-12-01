package com.newcrisp.chat;

import com.newcrisp.chat.ChatModels.Outbox;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.connection.DefaultMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RedisChatClusterBusTest {

    @Test
    @SuppressWarnings("unchecked")
    void broadcastAndReceive_dispatchesOutboxToLocalWebSocket() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ChatWebSocket ws = mock(ChatWebSocket.class);
        ObjectProvider<ChatWebSocket> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(ws);

        ObjectMapper mapper = new ObjectMapper();
        RedisChatClusterBus bus = new RedisChatClusterBus(redis, mapper, provider, "newcrisp:chat:events");

        Outbox outbox = new Outbox(42L, 1L, "00000000-0000-0000-0000-000000000001", 3L, 0, null);
        bus.broadcastOutbox(outbox);

        verify(redis).convertAndSend(eq("newcrisp:chat:events"), contains("\"kind\":\"OUTBOX\""));

        String json = mapper.writeValueAsString(
                new RedisChatClusterBus.ClusterFrame("OUTBOX", outbox, 0L, null, null, null, false));
        bus.onMessage(new DefaultMessage("newcrisp:chat:events".getBytes(StandardCharsets.UTF_8),
                json.getBytes(StandardCharsets.UTF_8)), null);

        verify(ws).deliverOutboxLocally(outbox);
    }

    @Test
    @SuppressWarnings("unchecked")
    void distributedLock_usesSetIfAbsentAndLuaRelease() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(eq("lock:1"), anyString(), eq(Duration.ofSeconds(3)))).thenReturn(true, false);

        ObjectProvider<ChatWebSocket> provider = mock(ObjectProvider.class);
        RedisChatClusterBus bus = new RedisChatClusterBus(redis, new ObjectMapper(), provider, "newcrisp:chat:events");

        assertThat(bus.tryAcquireDispatchLock("lock:1", Duration.ofSeconds(3))).isTrue();
        assertThat(bus.tryAcquireDispatchLock("lock:1", Duration.ofSeconds(3))).isFalse();

        bus.releaseDispatchLock("lock:1");
        verify(redis).execute(any(), eq(java.util.List.of("lock:1")), anyString());
    }
}
