package com.pet.module.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.common.vo.PageVO;
import com.pet.module.notification.entity.Notification;
import com.pet.module.notification.mapper.NotificationMapper;
import com.pet.module.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final WebSocketChannelImpl webSocketChannel;

    @Override
    public void send(Long userId, String title, String content, Integer type) {
        Notification notification = new Notification();
        notification.setId(SnowflakeIdUtil.nextId());
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setReadStatus(0);
        notificationMapper.insert(notification);
        // 实时推送给前端
        webSocketChannel.sendToUser(userId, title, content, type);
    }

    @Override
    public PageVO<Notification> getList(Long userId, int page, int size) {
        return search(userId, null, null, null, null, null, page, size);
    }

    @Override
    public PageVO<Notification> search(Long userId, Integer type, Integer readStatus,
                                       String keyword, LocalDateTime startDate, LocalDateTime endDate,
                                       int page, int size) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(type != null, Notification::getType, type)
                .eq(readStatus != null, Notification::getReadStatus, readStatus)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Notification::getTitle, keyword)
                        .or()
                        .like(Notification::getContent, keyword))
                .ge(startDate != null, Notification::getCreateTime, startDate)
                .le(endDate != null, Notification::getCreateTime, endDate)
                .orderByDesc(Notification::getCreateTime);

        Page<Notification> result = notificationMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageVO<>(result.getRecords(), result.getTotal(), page, size);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return notificationMapper.selectCount(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getReadStatus, 0)
        );
    }

    @Override
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification != null && notification.getUserId().equals(userId)) {
            notification.setReadStatus(1);
            notificationMapper.updateById(notification);
        }
    }

    @Override
    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }

    @Override
    public void delete(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null || !notification.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        notificationMapper.deleteById(notificationId);
    }

    @Override
    public void sendFosterLogUpdate(Long userId, Long recordId) {
        send(userId, "寄养日志更新", "您的寄养宠物有新的日志更新，请查看", 2);
        webSocketChannel.sendFosterLogPush(userId, java.util.Map.of("recordId", recordId, "message", "寄养日志已更新"));
    }
}
