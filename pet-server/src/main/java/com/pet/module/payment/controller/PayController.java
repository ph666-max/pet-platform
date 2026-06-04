package com.pet.module.payment.controller;

import com.pet.common.vo.Result;
import com.pet.module.payment.service.PayService;
import com.pet.module.payment.vo.PayVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@Tag(name = "支付接口")
@RestController
@RequestMapping("/v1/pay")
@RequiredArgsConstructor
public class PayController {

    private final PayService payService;

    @Profile("!prod")
    @Operation(summary = "模拟支付（仅开发环境）")
    @PostMapping("/{payNo}/mock-pay")
    public Result<PayVO> mockPay(@RequestAttribute("userId") Long userId,
                                 @PathVariable String payNo) {
        return Result.ok(payService.mockPayCallback(payNo));
    }

    @Operation(summary = "创建支付单")
    @PostMapping("/create")
    public Result<PayVO> createPay(@RequestAttribute("userId") Long userId,
                                   @RequestParam Long orderId,
                                   @RequestParam(defaultValue = "1") Integer payType) {
        return Result.ok(payService.createPayOrder(userId, orderId, payType));
    }
}
