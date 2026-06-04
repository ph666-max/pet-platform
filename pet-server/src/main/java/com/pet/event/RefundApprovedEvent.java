package com.pet.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RefundApprovedEvent extends ApplicationEvent {

    private final Long orderId;
    private final Long refundOrderId;

    public RefundApprovedEvent(Object source, Long orderId, Long refundOrderId) {
        super(source);
        this.orderId = orderId;
        this.refundOrderId = refundOrderId;
    }
}
