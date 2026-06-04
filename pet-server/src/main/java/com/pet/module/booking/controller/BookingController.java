package com.pet.module.booking.controller;

import com.pet.common.vo.Result;
import com.pet.module.booking.dto.BookingCreateDTO;
import com.pet.module.booking.dto.BookingRescheduleDTO;
import com.pet.module.booking.dto.ServiceCompleteDTO;
import com.pet.module.booking.service.BookingService;
import com.pet.module.booking.vo.BookingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "服务预约")
@RestController
@RequestMapping("/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "创建预约")
    public Result<BookingVO> create(@RequestAttribute("userId") Long userId,
                                    @Valid @RequestBody BookingCreateDTO dto) {
        return Result.ok(bookingService.createBooking(userId, dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "预约详情")
    public Result<BookingVO> getById(@RequestAttribute("userId") Long userId,
                                     @PathVariable Long id) {
        return Result.ok(bookingService.getById(userId, id));
    }

    @GetMapping
    @Operation(summary = "我的预约列表")
    public Result<List<BookingVO>> getList(@RequestAttribute("userId") Long userId) {
        return Result.ok(bookingService.getList(userId));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "服务完工")
    public Result<Void> complete(@PathVariable Long id, @Valid @RequestBody ServiceCompleteDTO dto) {
        bookingService.completeService(id, dto);
        return Result.ok();
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消预约")
    public Result<Void> cancel(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        bookingService.cancel(userId, id);
        return Result.ok();
    }

    @PutMapping("/{id}/reschedule")
    @Operation(summary = "预约改期")
    public Result<Void> reschedule(@RequestAttribute("userId") Long userId,
                                   @PathVariable Long id,
                                   @Valid @RequestBody BookingRescheduleDTO dto) {
        bookingService.reschedule(userId, id, dto);
        return Result.ok();
    }

    // FIXED by Claude: 新增可预约时段查询端点
    @GetMapping("/slots")
    @Operation(summary = "查询可预约时段")
    public Result<java.util.List<java.util.Map<String, Object>>> slots(@RequestParam Long storeId,
                                                                       @RequestParam String date) {
        java.time.LocalDate d = java.time.LocalDate.parse(date);
        return Result.ok(bookingService.getAvailableSlots(storeId, d));
    }
}
