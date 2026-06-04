package com.pet.module.order.controller;

import com.pet.common.vo.Result;
import com.pet.module.order.dto.CartItemDTO;
import com.pet.module.order.service.CartService;
import com.pet.module.order.vo.CartCheckoutVO;
import com.pet.module.order.vo.CartItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "购物车接口")
@RestController
@RequestMapping("/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "加入购物车")
    @PostMapping
    public Result<Void> addItem(@RequestAttribute("userId") Long userId,
                                @Valid @RequestBody CartItemDTO dto) {
        cartService.addItem(userId, dto);
        return Result.ok();
    }

    // FIXED by Claude: 支持修改数量+切换选中，checked 可选
    @Operation(summary = "修改数量或切换选中")
    @PutMapping("/{id}")
    public Result<Void> updateItem(@RequestAttribute("userId") Long userId,
                                   @PathVariable Long id,
                                   @RequestBody java.util.Map<String, Integer> body) {
        if (body.containsKey("quantity")) {
            cartService.updateQuantity(userId, id, body.get("quantity"));
        }
        if (body.containsKey("checked")) {
            cartService.toggleCheck(userId, id, body.get("checked"));
        }
        return Result.ok();
    }

    @Operation(summary = "全选/取消全选")
    @PutMapping("/check-all")
    public Result<Void> checkAll(@RequestAttribute("userId") Long userId,
                                 @RequestBody java.util.Map<String, Integer> body) {
        cartService.checkAll(userId, body.getOrDefault("checked", 1));
        return Result.ok();
    }

    @Operation(summary = "删除购物车项")
    @DeleteMapping("/{id}")
    public Result<Void> removeItem(@RequestAttribute("userId") Long userId,
                                   @PathVariable Long id) {
        cartService.removeItem(userId, id);
        return Result.ok();
    }

    @Operation(summary = "清空购物车")
    @DeleteMapping("/all")
    public Result<Void> clearAll(@RequestAttribute("userId") Long userId) {
        cartService.clearAll(userId);
        return Result.ok();
    }

    @Operation(summary = "购物车列表")
    @GetMapping
    public Result<List<CartItemVO>> getList(@RequestAttribute("userId") Long userId) {
        return Result.ok(cartService.getList(userId));
    }

    @Operation(summary = "结算预计算")
    @GetMapping("/checkout")
    public Result<CartCheckoutVO> checkout(@RequestAttribute("userId") Long userId) {
        return Result.ok(cartService.checkout(userId));
    }
}
