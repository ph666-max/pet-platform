package com.pet.module.payment.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.Result;
import com.pet.module.payment.dto.RefundQueryDTO;
import com.pet.module.payment.service.RefundService;
import com.pet.module.payment.vo.RefundVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理后台-退款管理")
@RestController
@RequestMapping("/v1/admin/refunds")
@RequiredArgsConstructor
@RequirePermission("order:refund")
public class RefundAdminController {

    private final RefundService refundService;

    @GetMapping
    @Operation(summary = "退款列表查询")
    public Result<List<RefundVO>> list(@ModelAttribute RefundQueryDTO dto) {
        return Result.ok(refundService.adminQuery(dto));
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "审核通过")
    public Result<RefundVO> approve(@PathVariable Long id,
                                     @RequestParam(defaultValue = "") String remark) {
        return Result.ok(refundService.approve(id, remark));
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "审核拒绝")
    public Result<RefundVO> reject(@PathVariable Long id,
                                    @RequestParam(defaultValue = "") String remark) {
        return Result.ok(refundService.reject(id, remark));
    }
}
