package com.newcrisp.chat;

import com.newcrisp.chat.ChatModels.Outbox;
import java.time.Duration;

/**
 * 跨实例 WebSocket 事件广播与调度锁总线。
 *
 * <p>单机模式使用 {@link LocalChatClusterBus} 直接投递本机内存会话；
 * 多实例模式使用 {@link RedisChatClusterBus} 通过 Redis Pub/Sub 广播到所有实例。</p>
 */
interface ChatClusterBus {

    void broadcastOutbox(Outbox event);

    void broadcastTyping(long tenantId, String conversationId, String sender, String customerId, boolean active);

    void broadcastPresence(long tenantId);

    boolean tryAcquireDispatchLock(String lockKey, Duration ttl);

    void releaseDispatchLock(String lockKey);
}
