package com.pet.module.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
// FIXED by Claude: 使用 OrderStatusEnum 替代硬编码
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.event.RefundApprovedEvent;
import com.pet.module.order.enums.OrderStatusEnum;
import com.pet.module.order.service.OrderService;
import com.pet.module.order.vo.OrderVO;
import com.pet.module.payment.dto.RefundDTO;
import com.pet.module.payment.dto.RefundQueryDTO;
import com.pet.module.payment.entity.RefundOrder;
import com.pet.module.payment.enums.RefundStatusEnum;
import com.pet.module.payment.mapper.RefundOrderMapper;
import com.pet.module.payment.service.RefundService;
import com.pet.module.payment.vo.RefundVO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final RefundOrderMapper refundOrderMapper;
    private final OrderService orderService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public RefundVO applyRefund(Long userId, RefundDTO dto) {
        // 幂等：同一订单只能退款一次
        Long existCount = refundOrderMapper.selectCount(
                new LambdaQueryWrapper<RefundOrder>()
                        .eq(RefundOrder::getOrderId, dto.getOrderId())
                        .eq(RefundOrder::getUserId, userId));
        if (existCount > 0) {
            throw new BizException("该订单已申请退款，不可重复申请");
        }

        // 校验订单存在且属于当前用户 [SEC-001]
        OrderVO order = orderService.getById(userId, dto.getOrderId());

        // FIXED by Claude: 使用状态机校验替代硬编码
        if (order.getStatus() != OrderStatusEnum.PENDING_SHIP_OR_ARRIVAL.getCode()
                && order.getStatus() != OrderStatusEnum.IN_TRANSIT_OR_SERVICE.getCode()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "当前订单状态不可申请退款");
        }
        // 金额校验
        if (dto.getAmount().compareTo(order.getPayAmount()) > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "退款金额不能超过订单实付金额");
        }

        RefundOrder refundOrder = new RefundOrder();
        refundOrder.setId(SnowflakeIdUtil.nextId());
        refundOrder.setOrderId(dto.getOrderId());
        refundOrder.setUserId(userId);
        refundOrder.setAmount(dto.getAmount());
        refundOrder.setReason(dto.getReason());
        refundOrder.setStatus(RefundStatusEnum.PENDING.getCode());
        refundOrderMapper.insert(refundOrder);

        return toVO(refundOrder, order.getOrderNo());
    }

    @Override
    public RefundVO getRefundByOrderId(Long userId, Long orderId) {
        RefundOrder refundOrder = refundOrderMapper.selectOne(
                new LambdaQueryWrapper<RefundOrder>()
                        .eq(RefundOrder::getOrderId, orderId)
                        .eq(RefundOrder::getUserId, userId)
                        .orderByDesc(RefundOrder::getCreateTime)
                        .last("LIMIT 1"));
        if (refundOrder == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        String orderNo = null;
        try {
            OrderVO order = orderService.getById(userId, orderId);
            orderNo = order.getOrderNo();
        } catch (Exception ignored) {
        }
        return toVO(refundOrder, orderNo);
    }

    @Override
    @Transactional
    public RefundVO approve(Long refundOrderId, String adminRemark) {
        RefundOrder refundOrder = refundOrderMapper.selectById(refundOrderId);
        if (refundOrder == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (refundOrder.getStatus() != RefundStatusEnum.PENDING.getCode()) {
            throw new BizException("退款申请已处理，不可重复操作");
        }

        refundOrder.setStatus(RefundStatusEnum.APPROVED.getCode());
        refundOrder.setAdminRemark(adminRemark);
        refundOrderMapper.updateById(refundOrder);

        // 发布事件 → 库存回滚 + 订单状态回滚（AFTER_COMMIT）
        eventPublisher.publishEvent(new RefundApprovedEvent(this, refundOrder.getOrderId(), refundOrderId));

        return toVO(refundOrder, null);
    }

    @Override
    @Transactional
    public RefundVO reject(Long refundOrderId, String adminRemark) {
        RefundOrder refundOrder = refundOrderMapper.selectById(refundOrderId);
        if (refundOrder == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (refundOrder.getStatus() != RefundStatusEnum.PENDING.getCode()) {
            throw new BizException("退款申请已处理，不可重复操作");
        }

        refundOrder.setStatus(RefundStatusEnum.REJECTED.getCode());
        refundOrder.setAdminRemark(adminRemark);
        refundOrderMapper.updateById(refundOrder);

        return toVO(refundOrder, null);
    }

    @Override
    public List<RefundVO> adminQuery(RefundQueryDTO dto) {
        LambdaQueryWrapper<RefundOrder> wrapper = new LambdaQueryWrapper<>();
        if (dto.getOrderId() != null) {
            wrapper.eq(RefundOrder::getOrderId, dto.getOrderId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(RefundOrder::getStatus, dto.getStatus());
        }
        if (dto.getStartTime() != null) {
            wrapper.ge(RefundOrder::getCreateTime, dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            wrapper.le(RefundOrder::getCreateTime, dto.getEndTime());
        }
        wrapper.orderByDesc(RefundOrder::getCreateTime);

        Page<RefundOrder> page = new Page<>(dto.getPage(), dto.getSize());
        Page<RefundOrder> result = refundOrderMapper.selectPage(page, wrapper);

        return result.getRecords().stream()
                .map(r -> toVO(r, null))
                .collect(Collectors.toList());
    }

    private RefundVO toVO(RefundOrder refundOrder, String orderNo) {
        RefundVO vo = new RefundVO();
        vo.setId(refundOrder.getId());
        vo.setOrderNo(orderNo);
        vo.setAmount(refundOrder.getAmount());
        vo.setReason(refundOrder.getReason());
        vo.setStatus(refundOrder.getStatus());
        vo.setTransactionId(refundOrder.getTransactionId());
        vo.setCreateTime(refundOrder.getCreateTime());
        return vo;
    }
}
