package com.pet.module.payment.service;

import com.pet.module.payment.vo.PayVO;

public interface PayService {

    PayVO createPayOrder(Long userId, Long orderId, Integer payType);

    PayVO mockPayCallback(String payNo);

    void cancelExpiredOrders();
}
