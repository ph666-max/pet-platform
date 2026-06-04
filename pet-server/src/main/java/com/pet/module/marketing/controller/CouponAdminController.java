package com.pet.module.marketing.controller;

import com.pet.common.vo.Result;
import com.pet.module.marketing.dto.CouponCreateDTO;
import com.pet.module.marketing.service.CouponService;
import com.pet.module.marketing.vo.CouponVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理后台-优惠券管理")
@RestController
@RequestMapping("/v1/admin/coupons")
@RequiredArgsConstructor
public class CouponAdminController {

    private final CouponService couponService;

    @PostMapping
    @Operation(summary = "创建优惠券")
    public Result<CouponVO> create(@Valid @RequestBody CouponCreateDTO dto) {
        return Result.ok(couponService.create(dto));
    }

    @GetMapping
    @Operation(summary = "优惠券列表")
    public Result<List<CouponVO>> list() {
        return Result.ok(couponService.adminList());
    }
}
