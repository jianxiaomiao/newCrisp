package com.newcrisp.chat;

import com.newcrisp.chat.ChatModels.Outbox;
import java.time.Duration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "newcrisp.cluster.redis", name = "enabled", havingValue = "false", matchIfMissing = true)
class LocalChatClusterBus implements ChatClusterBus {

    private final ObjectProvider<ChatWebSocket> webSocketProvider;

    LocalChatClusterBus(ObjectProvider<ChatWebSocket> webSocketProvider) {
        this.webSocketProvider = webSocketProvider;
    }

    @Override
    public void broadcastOutbox(Outbox event) {
        ChatWebSocket ws = webSocketProvider.getIfAvailable();
        if (ws != null) {
            ws.deliverOutboxLocally(event);
        }
    }

    @Override
    public void broadcastTyping(long tenantId, String conversationId, String sender, String customerId, boolean active) {
        ChatWebSocket ws = webSocketProvider.getIfAvailable();
        if (ws != null) {
            ws.deliverTypingLocally(tenantId, conversationId, sender, customerId, active);
        }
    }

    @Override
    public void broadcastPresence(long tenantId) {
        ChatWebSocket ws = webSocketProvider.getIfAvailable();
        if (ws != null) {
            ws.deliverPresenceLocally(tenantId);
        }
    }

    @Override
    public boolean tryAcquireDispatchLock(String lockKey, Duration ttl) {
        return true;
    }

    @Override
    public void releaseDispatchLock(String lockKey) {
        // 单机模式无需释放分布式锁
    }
}
