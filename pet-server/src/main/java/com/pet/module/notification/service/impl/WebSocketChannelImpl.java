package com.pet.module.notification.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketChannelImpl {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 向指定用户推送通知
     */
    public void sendToUser(Long userId, String title, String content, Integer type) {
        try {
            Map<String, Object> payload = Map.of(
                    "title", title,
                    "content", content,
                    "type", type,
                    "timestamp", System.currentTimeMillis()
            );
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/topic/notifications",
                    payload
            );
            log.debug("WebSocket 推送通知: userId={}, title={}", userId, title);
        } catch (Exception e) {
            log.warn("WebSocket 推送失败(不影响业务): userId={}, error={}", userId, e.getMessage());
        }
    }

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
