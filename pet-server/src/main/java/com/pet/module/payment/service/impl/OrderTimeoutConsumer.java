package com.pet.module.payment.service.impl;

import com.pet.common.config.RabbitConfig;
import com.pet.module.payment.service.PayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutConsumer {

    private final PayService payService;

    @Scheduled(fixedDelay = 300000)
    @SchedulerLock(name = "cancelExpiredOrders", lockAtLeastFor = "PT1M", lockAtMostFor = "PT5M")
    public void scheduledCancelExpired() {
        log.debug("定时任务：扫描过期未支付订单...");
        try {
            payService.cancelExpiredOrders();
        } catch (Exception e) {
            log.error("定时取消过期订单失败", e);
        }
    }

    // @RabbitListener(queues = RabbitConfig.QUEUE_ORDER_TIMEOUT)
    public void onTimeoutMessage(String payNo) {
        log.debug("延时队列暂未启用，仅依赖 @Scheduled 兜底: payNo={}", payNo);
    }
}
