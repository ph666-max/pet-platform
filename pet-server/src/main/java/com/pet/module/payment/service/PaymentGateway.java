package com.pet.module.payment.service;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentGateway {

    UnifiedOrderResult unifiedOrder(String payNo, Long orderId, BigDecimal amount);

    PayQueryResult query(String transactionId);

    RefundResult refund(String transactionId, BigDecimal amount);

    boolean verifyCallback(Map<String, String> params);

    record UnifiedOrderResult(String transactionId, String payUrl) {}

    record PayQueryResult(String transactionId, int status) {}

    record RefundResult(String refundId, boolean success) {}
}
