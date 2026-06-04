package com.pet.module.booking.event;

import lombok.Getter;

@Getter
public class BookingCompletedEvent {

    private final Long bookingId;
    private final Long orderId;
    private final Long userId;
    private final String serviceType;

    public BookingCompletedEvent(Long bookingId, Long orderId, Long userId, String serviceType) {
        this.bookingId = bookingId;
        this.orderId = orderId;
        this.userId = userId;
        this.serviceType = serviceType;
    }
}
