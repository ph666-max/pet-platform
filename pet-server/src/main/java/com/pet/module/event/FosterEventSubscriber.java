package com.pet.module.event;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.module.foster.entity.FosterRecord;
import com.pet.module.foster.enums.FosterStatusEnum;
import com.pet.module.foster.event.FosterSettlementEvent;
import com.pet.module.foster.mapper.FosterRecordMapper;
import com.pet.module.notification.service.NotificationService;
import com.pet.module.order.enums.OrderTypeEnum;
import com.pet.module.order.event.OrderPaidEvent;
import com.pet.module.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class FosterEventSubscriber {

    private final OrderService orderService;
    private final NotificationService notificationService;
    private final FosterRecordMapper fosterRecordMapper;

    /**
     * 寄养结算 → 同步订单状态 + 发送通知 [ARCH-002]
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFosterSettled(FosterSettlementEvent event) {
        log.info("寄养结算事件处理: fosterRecordId={}, orderId={}, totalFee={}",
                event.getFosterRecordId(), event.getOrderId(), event.getTotalFee());

        // 同步订单状态 → 40（待评价）
        try {
            if (event.getOrderId() != null) {
                orderService.updateStatus(event.getOrderId(), 40);
            }
        } catch (Exception e) {
            log.error("同步订单状态失败: orderId={}", event.getOrderId(), e);
        }

        // 发送通知给用户
        try {
            notificationService.send(event.getUserId(), "寄养退房结算完成",
                    "您的寄养费用已结算，总费用: " + event.getTotalFee() + "元", 2);
        } catch (Exception e) {
            log.error("发送通知失败: userId={}", event.getUserId(), e);
        }
    }

    /**
     * 寄养订单支付成功 → 更新寄养记录状态为已完成
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPaid(OrderPaidEvent event) {
        if (event.getOrderType() != OrderTypeEnum.FOSTER.getCode()) return;

        log.info("寄养订单支付成功事件: orderId={}", event.getOrderId());

        try {
            FosterRecord record = fosterRecordMapper.selectOne(
                    new LambdaQueryWrapper<FosterRecord>()
                            .eq(FosterRecord::getOrderId, event.getOrderId())
            );
            if (record == null) {
                log.warn("未找到关联的寄养记录: orderId={}", event.getOrderId());
                return;
            }
            if (record.getStatus() == FosterStatusEnum.PENDING_SETTLEMENT.getCode()) {
                record.setStatus(FosterStatusEnum.COMPLETED.getCode());
                fosterRecordMapper.updateById(record);
                log.info("寄养记录状态更新为已完成: fosterRecordId={}", record.getId());
            }
        } catch (Exception e) {
            log.error("更新寄养记录状态失败: orderId={}", event.getOrderId(), e);
        }
    }
}
