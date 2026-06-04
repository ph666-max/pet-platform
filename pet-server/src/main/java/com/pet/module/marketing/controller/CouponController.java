package com.pet.module.marketing.controller;

import com.pet.common.annotation.RateLimit;
import com.pet.common.vo.Result;
import com.pet.module.marketing.service.CouponService;
import com.pet.module.marketing.vo.CouponVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "优惠券接口")
@RestController
@RequestMapping("/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @RateLimit(maxRequests = 5, timeWindowSeconds = 60, message = "领券过于频繁，请稍后再试")
    @PostMapping("/{id}/claim")
    @Operation(summary = "领取优惠券")
    public Result<Void> claim(@RequestAttribute("userId") Long userId,
                              @PathVariable Long id) {
        couponService.claim(userId, id);
        return Result.ok();
    }

    @GetMapping
    @Operation(summary = "可用优惠券列表")
    public Result<List<CouponVO>> getAvailable(@RequestAttribute("userId") Long userId,
                                               @RequestParam(defaultValue = "0") BigDecimal orderAmount) {
        return Result.ok(couponService.getAvailable(userId, orderAmount));
    }

    @GetMapping("/mine")
    @Operation(summary = "我的优惠券")
    public Result<List<CouponVO>> getMine(@RequestAttribute("userId") Long userId,
                                          @RequestParam(required = false) Integer status) {
        return Result.ok(couponService.getMine(userId, status));
    }
}
