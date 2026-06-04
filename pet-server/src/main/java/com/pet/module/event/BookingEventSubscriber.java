package com.pet.module.event;

import com.pet.module.booking.event.BookingCompletedEvent;
import com.pet.module.notification.service.NotificationService;
import com.pet.module.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventSubscriber {

    private final OrderService orderService;
    private final NotificationService notificationService;

    /**
     * 预约完工 → 同步订单状态 + 发送通知 [ARCH-002]
     * 使用 @TransactionalEventListener(AFTER_COMMIT) 确保事务提交后才执行
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingCompleted(BookingCompletedEvent event) {
        log.info("预约完工事件处理: bookingId={}, orderId={}", event.getBookingId(), event.getOrderId());

        // FIXED by Claude: 解除注释，服务完工后同步订单状态 30→40（待评价）
        // 1. 同步订单状态 30→40（待评价）[ARCH-001] 通过 OrderService 接口
        try {
            if (event.getOrderId() != null) {
                orderService.updateStatus(event.getOrderId(), 40);
            }
        } catch (Exception e) {
            log.error("同步订单状态失败: orderId={}", event.getOrderId(), e);
        }

        // 2. 发送通知给用户
        try {
            notificationService.send(event.getUserId(), "服务已完成",
                    "您的服务已完工，请查看完工照片并评价", 2);
        } catch (Exception e) {
            log.error("发送通知失败: userId={}", event.getUserId(), e);
        }
    }
}
