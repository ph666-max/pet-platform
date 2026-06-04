package com.pet.module.logistics.service.impl;

import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.module.logistics.entity.DeliveryTemplate;
import com.pet.module.logistics.mapper.DeliveryTemplateMapper;
import com.pet.module.logistics.service.DeliveryService;
import com.pet.module.logistics.vo.TimeSlotVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryTemplateMapper deliveryTemplateMapper;

    @Override
    public BigDecimal calculateFreight(Long templateId, int quantity, BigDecimal weight) {
        DeliveryTemplate template = deliveryTemplateMapper.selectById(templateId);
        if (template == null) {
            return BigDecimal.ZERO;
        }
        if (template.getType() == 1) {
            // 包邮
            return BigDecimal.ZERO;
        }
        if (template.getType() == 2) {
            // 按件数
            if (quantity <= template.getFirstUnit()) {
                return template.getFirstFee();
            }
            int extra = quantity - template.getFirstUnit();
            int extraUnits = (int) Math.ceil((double) extra / template.getContinueUnit());
            return template.getFirstFee().add(template.getContinueFee().multiply(BigDecimal.valueOf(extraUnits)));
        }
        if (template.getType() == 3) {
            // 按重量
            if (weight.compareTo(BigDecimal.valueOf(template.getFirstUnit())) <= 0) {
                return template.getFirstFee();
            }
            BigDecimal extraWeight = weight.subtract(BigDecimal.valueOf(template.getFirstUnit()));
            BigDecimal continueUnits = extraWeight.divide(BigDecimal.valueOf(template.getContinueUnit()), 0, java.math.RoundingMode.CEILING);
            return template.getFirstFee().add(template.getContinueFee().multiply(continueUnits));
        }
        return BigDecimal.ZERO;
    }

    @Override
    public List<TimeSlotVO> getAvailableTimeSlots(LocalDate date) {
        List<TimeSlotVO> slots = new ArrayList<>();
        String[] timeSlots = {"09:00-11:00", "11:00-13:00", "14:00-16:00", "16:00-18:00"};
        for (String slot : timeSlots) {
            slots.add(new TimeSlotVO(slot, true));
        }
        return slots;
    }
}
