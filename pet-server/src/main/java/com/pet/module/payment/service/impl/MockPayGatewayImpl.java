package com.pet.module.payment.service.impl;

import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.payment.service.PaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Component
@Profile("!prod")
public class MockPayGatewayImpl implements PaymentGateway {

    @Override
    public UnifiedOrderResult unifiedOrder(String payNo, Long orderId, BigDecimal amount) {
        String transactionId = "MOCK_" + SnowflakeIdUtil.nextIdStr();
        log.info("Mock支付统下单: payNo={}, orderId={}, amount={}, transactionId={}", payNo, orderId, amount, transactionId);
        return new UnifiedOrderResult(transactionId, null);
    }

    @Override
    public PayQueryResult query(String transactionId) {
        return new PayQueryResult(transactionId, 20);
    }

    @Override
    public RefundResult refund(String transactionId, BigDecimal amount) {
        String refundId = "MOCK_REFUND_" + SnowflakeIdUtil.nextIdStr();
        log.info("Mock退款: transactionId={}, amount={}, refundId={}", transactionId, amount, refundId);
        return new RefundResult(refundId, true);
    }

    @Override
    public boolean verifyCallback(Map<String, String> params) {
        log.error("SECURITY WARNING: MockPayGatewayImpl.verifyCallback() always returns true! "
                + "This MUST be replaced with a real payment gateway before production deployment. "
                + "Params received: {}", params.keySet());
        return true;
    }
}
