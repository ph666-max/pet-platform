package com.pet.event;

// FIXED by Claude: 使用 OrderStatusEnum 替代硬编码整数
import com.pet.module.order.enums.OrderStatusEnum;
import com.pet.module.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class RefundEventSubscriber {

    private final OrderService orderService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRefundApproved(RefundApprovedEvent event) {
        orderService.updateStatus(event.getOrderId(), OrderStatusEnum.CANCELLED.getCode());
    }
}
