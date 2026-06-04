package com.pet.module.payment.controller;

import com.pet.common.vo.Result;
import com.pet.module.payment.dto.RefundDTO;
import com.pet.module.payment.service.RefundService;
import com.pet.module.payment.vo.RefundVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "退款接口")
@RestController
@RequestMapping("/v1/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @Operation(summary = "申请退款")
    @PostMapping
    public Result<RefundVO> apply(@RequestAttribute("userId") Long userId,
                                  @Valid @RequestBody RefundDTO dto) {
        return Result.ok(refundService.applyRefund(userId, dto));
    }

    @Operation(summary = "查询退款详情")
    @GetMapping("/{orderId}")
    public Result<RefundVO> detail(@RequestAttribute("userId") Long userId,
                                   @PathVariable Long orderId) {
        return Result.ok(refundService.getRefundByOrderId(userId, orderId));
    }
}
