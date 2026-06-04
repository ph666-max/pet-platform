package com.pet.module.logistics.service;

import com.pet.module.logistics.vo.TimeSlotVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DeliveryService {

    BigDecimal calculateFreight(Long templateId, int quantity, BigDecimal weight);

    List<TimeSlotVO> getAvailableTimeSlots(LocalDate date);
}
