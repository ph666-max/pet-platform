package com.pet.module.payment.service.impl;

import com.pet.module.payment.service.PaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Component
@Profile("prod")
public class WechatPayGatewayImpl implements PaymentGateway {

    @Override
    public UnifiedOrderResult unifiedOrder(String payNo, Long orderId, BigDecimal amount) {
        throw new UnsupportedOperationException("WechatPayGatewayImpl.unifiedOrder() not yet implemented");
    }

    @Override
    public PayQueryResult query(String transactionId) {
        throw new UnsupportedOperationException("WechatPayGatewayImpl.query() not yet implemented");
    }

    @Override
    public RefundResult refund(String transactionId, BigDecimal amount) {
        throw new UnsupportedOperationException("WechatPayGatewayImpl.refund() not yet implemented");
    }

    @Override
    public boolean verifyCallback(Map<String, String> params) {
        throw new UnsupportedOperationException("WechatPayGatewayImpl.verifyCallback() not yet implemented");
    }
}
