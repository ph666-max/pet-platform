package com.pet.module.foster.event;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FosterSettlementEvent {

    private Long fosterRecordId;
    private Long userId;
    private BigDecimal totalFee;
    private Long orderId;

    public FosterSettlementEvent(Long fosterRecordId, Long userId, BigDecimal totalFee, Long orderId) {
        this.fosterRecordId = fosterRecordId;
        this.userId = userId;
        this.totalFee = totalFee;
        this.orderId = orderId;
    }
}
