package com.pet.module.schedule.controller;

import com.pet.common.annotation.DataScope;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.vo.Result;
import com.pet.module.schedule.entity.ScheduleInstance;
import com.pet.module.schedule.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag(name = "排班管理（员工）")
@RestController
@RequestMapping("/v1/employee/schedules")
@RequiredArgsConstructor
public class ScheduleEmployeeController {

    private final ScheduleService scheduleService;

    @GetMapping("/today")
    @DataScope
    @Operation(summary = "查询今日排班")
    public Result<List<ScheduleInstance>> getTodaySchedules(HttpServletRequest request) {
        Long storeId = (Long) request.getAttribute("storeId");
        if (storeId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "无法获取门店信息");
        }
        return Result.ok(scheduleService.getInstances(storeId, LocalDate.now(), LocalDate.now(), null));
    }

    @PostMapping("/leave")
    @DataScope
    @Operation(summary = "员工请假")
    public Result<Void> requestLeave(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long storeId = (Long) request.getAttribute("storeId");
        if (storeId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "无法获取门店信息");
        }
        LocalDate date = LocalDate.parse((String) body.get("date"));
        Integer serviceType = body.get("serviceType") != null ? ((Number) body.get("serviceType")).intValue() : null;
        scheduleService.lockTimeSlots(storeId, date, serviceType);
        return Result.ok();
    }
}
