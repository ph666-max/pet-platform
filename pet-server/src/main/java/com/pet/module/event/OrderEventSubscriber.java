package com.pet.module.event;

import com.pet.module.notification.service.NotificationService;
import com.pet.module.order.event.OrderCancelledEvent;
import com.pet.module.order.event.OrderPaidEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventSubscriber {

    private final NotificationService notificationService;
    //订单支付成功
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPaid(OrderPaidEvent event) {
        log.info("订单支付成功事件: orderId={}, orderNo={}", event.getOrderId(), event.getOrderNo());
        try {
            notificationService.send(event.getUserId(), "支付成功",
                    "订单 " + event.getOrderNo() + " 已支付成功，我们将尽快为您处理", 1);
        } catch (Exception e) {
            log.error("发送支付通知失败: orderId={}", event.getOrderId(), e);
        }
    }
    //订单取消
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCancelled(OrderCancelledEvent event) {
        log.info("订单取消事件: orderId={}, orderNo={}", event.getOrderId(), event.getOrderNo());
        try {
            notificationService.send(event.getUserId(), "订单已取消",
                    "订单 " + event.getOrderNo() + " 已取消", 1);
        } catch (Exception e) {
            log.error("发送取消通知失败: orderId={}", event.getOrderId(), e);
        }
    }
}
