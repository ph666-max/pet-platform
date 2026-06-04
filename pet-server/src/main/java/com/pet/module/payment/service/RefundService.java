package com.pet.module.payment.service;

import com.pet.module.payment.dto.RefundDTO;
import com.pet.module.payment.dto.RefundQueryDTO;
import com.pet.module.payment.vo.RefundVO;

import java.util.List;

public interface RefundService {

    RefundVO applyRefund(Long userId, RefundDTO dto);

    RefundVO getRefundByOrderId(Long userId, Long orderId);

    RefundVO approve(Long refundOrderId, String adminRemark);

    RefundVO reject(Long refundOrderId, String adminRemark);

    List<RefundVO> adminQuery(RefundQueryDTO dto);
}
