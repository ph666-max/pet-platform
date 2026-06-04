package com.pet.module.booking.controller;

import com.pet.common.annotation.DataScope;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.vo.Result;
import com.pet.module.booking.service.BookingCheckinService;
import com.pet.module.booking.vo.BookingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "预约核销")
@RestController
@RequestMapping("/v1/bookings")
@RequiredArgsConstructor
public class BookingCheckinController {

    private final BookingCheckinService bookingCheckinService;

    @PostMapping("/{id}/checkin")
    @Operation(summary = "核销预约")
    public Result<Void> checkin(@PathVariable Long id) {
        bookingCheckinService.checkin(id);
        return Result.ok();
    }

    @GetMapping("/today")
    @DataScope
    @Operation(summary = "员工今日任务看板")
    public Result<List<BookingVO>> getTodayBookings(HttpServletRequest request) {
        Long storeId = (Long) request.getAttribute("storeId");
        if (storeId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "无法获取员工门店信息");
        }
        return Result.ok(bookingCheckinService.getTodayBookings(storeId));
    }

    @GetMapping("/list")
    @DataScope
    @Operation(summary = "门店预约列表(支持日期+状态筛选)")
    public Result<List<BookingVO>> getList(HttpServletRequest request,
                                            @RequestParam(required = false) LocalDate date,
                                            @RequestParam(required = false) Integer status) {
        Long storeId = (Long) request.getAttribute("storeId");
        if (storeId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "无法获取员工门店信息");
        }
        return Result.ok(bookingCheckinService.getBookingsByStore(storeId, date, status));
    }
}
