package com.pet.module.order.event;

import lombok.Getter;

@Getter
public class OrderCancelledEvent {

    private final Long orderId;
    private final String orderNo;
    private final Long userId;
    private final Integer orderType;

    public OrderCancelledEvent(Long orderId, String orderNo, Long userId, Integer orderType) {
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.userId = userId;
        this.orderType = orderType;
    }
}
