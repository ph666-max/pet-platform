package com.pet.module.logistics.controller;

import com.pet.common.vo.Result;
import com.pet.module.logistics.service.DeliveryService;
import com.pet.module.logistics.vo.TimeSlotVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "配送接口")
@RestController
@RequestMapping("/v1/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Operation(summary = "获取可用配送时间段")
    @GetMapping("/time-slots")
    public Result<List<TimeSlotVO>> timeSlots(@RequestParam LocalDate date) {
        return Result.ok(deliveryService.getAvailableTimeSlots(date));
    }
}
