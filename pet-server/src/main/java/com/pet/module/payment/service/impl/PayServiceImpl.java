package com.pet.module.payment.service.impl;

// FIXED by Claude: 使用 OrderStatusEnum 替代硬编码整数
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.config.RabbitConfig;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.order.entity.Order;
import com.pet.module.order.enums.OrderStatusEnum;
import com.pet.module.order.enums.OrderTypeEnum;
import com.pet.module.order.event.OrderPaidEvent;
import com.pet.module.order.mapper.OrderMapper;
import com.pet.module.order.service.OrderService;
// ⚠️ 跨模块依赖说明：直接注入 OrderMapper 而非仅通过 OrderService，
// 原因：createPayOrder() 和 mockPayCallback() 需要 Order 实体做状态判断和金额读取，
// OrderService 只返回 VO，无法满足支付模块对实体字段的业务需求。
// 若后续重构，应在 OrderService 中补充返回 Entity 的内部方法。
import com.pet.module.payment.entity.PayOrder;
import com.pet.module.payment.enums.PayStatusEnum;
import com.pet.module.payment.enums.PayTypeEnum;
import com.pet.module.payment.mapper.PayOrderMapper;
import com.pet.module.payment.service.PayService;
import com.pet.module.payment.service.PaymentGateway;
import com.pet.module.payment.vo.PayVO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    private final PayOrderMapper payOrderMapper;
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final MockPayGatewayImpl mockPayGateway;
    private final RabbitTemplate rabbitTemplate;
    private final ApplicationEventPublisher eventPublisher;

    @PostConstruct
    public void warnIfMockGateway() {
        log.warn("=============================================================");
        log.warn("SECURITY: PayServiceImpl is using MockPayGatewayImpl!");
        log.warn("This gateway has NO real payment verification.");
        log.warn("Replace with a real PaymentGateway before production!");
        log.warn("=============================================================");
    }

    @Override
    @Transactional
    public PayVO createPayOrder(Long userId, Long orderId, Integer payType) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (order.getStatus() != OrderStatusEnum.PENDING_PAYMENT.getCode()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "订单状态不可支付");
        }

        // 检查是否已有支付单
        PayOrder existPay = payOrderMapper.selectOne(
                new LambdaQueryWrapper<PayOrder>()
                        .eq(PayOrder::getOrderId, orderId)
                        .eq(PayOrder::getStatus, PayStatusEnum.PENDING.getCode())
        );
        if (existPay != null) {
            return toVO(existPay, order.getOrderNo());
        }

        PayOrder payOrder = new PayOrder();
        payOrder.setId(SnowflakeIdUtil.nextId());
        payOrder.setPayNo(SnowflakeIdUtil.nextIdStr());
        payOrder.setOrderId(orderId);
        payOrder.setUserId(userId);
        payOrder.setAmount(order.getPayAmount());
        payOrder.setPayType(payType);
        payOrder.setStatus(PayStatusEnum.PENDING.getCode());
        payOrderMapper.insert(payOrder);

        // TODO V1.0: 启用延时队列消息发送
        // rabbitTemplate.convertAndSend(RabbitConfig.QUEUE_ORDER_TIMEOUT, payOrder.getPayNo());

        return toVO(payOrder, order.getOrderNo());
    }

    @Override
    @Transactional
    public PayVO mockPayCallback(String payNo) {
        PayOrder payOrder = payOrderMapper.selectOne(
                new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getPayNo, payNo)
        );
        if (payOrder == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }

        // 幂等校验：已处理则直接返回 [SEC-001]
        if (payOrder.getStatus() == PayStatusEnum.SUCCESS.getCode()) {
            Order order = orderMapper.selectById(payOrder.getOrderId());
            return toVO(payOrder, order.getOrderNo());
        }

        // Mock 支付直接标记成功
        PaymentGateway.UnifiedOrderResult result = mockPayGateway.unifiedOrder(
                payOrder.getPayNo(), payOrder.getOrderId(), payOrder.getAmount()
        );

        payOrder.setStatus(PayStatusEnum.SUCCESS.getCode());
        payOrder.setTransactionId(result.transactionId());
        payOrder.setPayTime(LocalDateTime.now());
        payOrderMapper.updateById(payOrder);

        // 更新订单状态：支付成功后进入下一阶段
        Order order = orderMapper.selectById(payOrder.getOrderId());
        if (order != null && order.getStatus() == OrderStatusEnum.PENDING_PAYMENT.getCode()) {
            if (order.getType() == OrderTypeEnum.FOSTER.getCode()) {
                // 寄养订单：支付直接完成
                order.setStatus(OrderStatusEnum.COMPLETED.getCode());
            } else {
                // 零售/服务订单：进入运输中/服务中
                order.setStatus(OrderStatusEnum.IN_TRANSIT_OR_SERVICE.getCode());
            }
            order.setPayTime(LocalDateTime.now());
            orderMapper.updateById(order);
        }

        log.info("支付成功: payNo={}, orderNo={}, amount={}", payNo, order.getOrderNo(), payOrder.getAmount());

        // 发布订单支付成功事件（AFTER_COMMIT 订阅者处理通知等后续逻辑）
        eventPublisher.publishEvent(new OrderPaidEvent(
                order.getId(), order.getOrderNo(), order.getUserId(), order.getType()));

        return toVO(payOrder, order.getOrderNo());
    }

    private static final int BATCH_SIZE = 500;

    @Override
    @Transactional
    public void cancelExpiredOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(30);
        java.util.List<PayOrder> expiredList = payOrderMapper.selectList(
                new LambdaQueryWrapper<PayOrder>()
                        .eq(PayOrder::getStatus, PayStatusEnum.PENDING.getCode())
                        .lt(PayOrder::getCreateTime, deadline)
                        .last("LIMIT " + BATCH_SIZE)
        );

        for (PayOrder payOrder : expiredList) {
            payOrder.setStatus(PayStatusEnum.CANCELLED.getCode());
            payOrderMapper.updateById(payOrder);

            try {
                // 走 OrderService.cancel() 保证库存回滚
                orderService.cancel(payOrder.getUserId(), payOrder.getOrderId());
            } catch (Exception e) {
                // 状态不符（可能已支付）跳过
                log.warn("自动取消订单失败: orderId={}, reason={}", payOrder.getOrderId(), e.getMessage());
            }
        }

        if (!expiredList.isEmpty()) {
            log.info("批量处理超时订单: {} 笔", expiredList.size());
        }
    }

    private PayVO toVO(PayOrder payOrder, String orderNo) {
        PayVO vo = new PayVO();
        vo.setPayNo(payOrder.getPayNo());
        vo.setOrderNo(orderNo);
        vo.setAmount(payOrder.getAmount());
        vo.setStatus(payOrder.getStatus());
        vo.setPayType(payOrder.getPayType());
        vo.setTransactionId(payOrder.getTransactionId());
        vo.setPayTime(payOrder.getPayTime());
        vo.setCreateTime(payOrder.getCreateTime());
        return vo;
    }
}
