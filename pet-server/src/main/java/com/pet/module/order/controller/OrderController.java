package com.pet.module.order.controller;

import com.pet.common.annotation.RateLimit;
import com.pet.common.vo.Result;
import com.pet.module.order.dto.OrderCreateDTO;
import com.pet.module.order.service.OrderService;
import com.pet.module.order.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "订单接口")
@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @RateLimit(maxRequests = 20, timeWindowSeconds = 60, message = "下单过于频繁，请稍后再试")
    @Operation(summary = "创建订单")
    @PostMapping
    public Result<OrderVO> create(@RequestAttribute("userId") Long userId,
                                  @Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok(orderService.createOrder(userId, dto));
    }

    @Operation(summary = "订单列表")
    @GetMapping
    public Result<List<OrderVO>> list(@RequestAttribute("userId") Long userId) {
        return Result.ok(orderService.getList(userId));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@RequestAttribute("userId") Long userId,
                                  @PathVariable Long id) {
        return Result.ok(orderService.getById(userId, id));
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        orderService.cancel(userId, id);
        return Result.ok();
    }
}
