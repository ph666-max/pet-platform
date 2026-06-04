package com.pet.module.notification.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketChannelImpl {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 推送寄养日志更新给用户
     */
    public void sendFosterLogPush(Long userId, Object logData) {
        try {
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/topic/foster-logs",
                    logData
            );
            log.info("WebSocket 推送寄养日志更新: userId={}", userId);
        } catch (Exception e) {
            log.error("WebSocket 推送失败: userId={}", userId, e);
        }
    }
}
