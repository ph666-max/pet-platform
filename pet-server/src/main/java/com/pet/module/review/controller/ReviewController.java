package com.pet.module.review.controller;

import com.pet.common.annotation.RateLimit;
import com.pet.common.vo.Result;
import com.pet.module.review.dto.ReviewSubmitDTO;
import com.pet.module.review.service.ReviewService;
import com.pet.module.review.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "评价服务")
@RestController
@RequestMapping("/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @RateLimit(maxRequests = 10, timeWindowSeconds = 60, message = "评价过于频繁，请稍后再试")
    @PostMapping
    @Operation(summary = "提交评价")
    public Result<ReviewVO> submit(@RequestAttribute("userId") Long userId,
                                   @Valid @RequestBody ReviewSubmitDTO dto) {
        return Result.ok(reviewService.submit(userId, dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "评价详情")
    public Result<ReviewVO> getById(@PathVariable Long id) {
        return Result.ok(reviewService.getById(id));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "商品评价列表")
    public Result<List<ReviewVO>> getByProductId(@PathVariable Long productId) {
        return Result.ok(reviewService.getByProductId(productId));
    }
}
