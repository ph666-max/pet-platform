package com.pet.module.order.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.PageVO;
import com.pet.common.vo.Result;
import com.pet.module.order.dto.AdminOrderQueryDTO;
import com.pet.module.order.service.OrderService;
import com.pet.module.order.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理后台-订单管理")
@RestController
@RequestMapping("/v1/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "订单列表（分页+筛选）")
    @RequirePermission("order:view")
    public Result<PageVO<OrderVO>> list(@Valid AdminOrderQueryDTO dto) {
        return Result.ok(orderService.queryAdminOrders(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "订单详情")
    @RequirePermission("order:view")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.ok(orderService.getAdminDetail(id));
    }

    @PostMapping("/{id}/ship")
    @Operation(summary = "发货")
    @RequirePermission("order:ship")
    public Result<Void> ship(@PathVariable Long id) {
        orderService.shipOrder(id);
        return Result.ok();
    }
}
