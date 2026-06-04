package com.pet.module.notification.service;

import com.pet.common.vo.PageVO;
import com.pet.module.notification.entity.Notification;

import java.time.LocalDateTime;

public interface NotificationService {

    void send(Long userId, String title, String content, Integer type);

    PageVO<Notification> getList(Long userId, int page, int size);

    PageVO<Notification> search(Long userId, Integer type, Integer readStatus,
                                String keyword, LocalDateTime startDate, LocalDateTime endDate,
                                int page, int size);

    Long getUnreadCount(Long userId);

    void markAsRead(Long userId, Long notificationId);

    void markAllAsRead(Long userId);

    void delete(Long userId, Long notificationId);

    void sendFosterLogUpdate(Long userId, Long recordId);
}
