package com.pet.module.store.controller;

import com.pet.common.vo.Result;
import com.pet.module.store.dto.StoreDTO;
import com.pet.module.store.service.StoreService;
import com.pet.module.store.vo.StoreVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "门店管理")
@RestController
@RequestMapping("/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @PostMapping
    @Operation(summary = "新增门店")
    public Result<StoreVO> create(@Valid @RequestBody StoreDTO dto) {
        return Result.ok(storeService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑门店")
    public Result<StoreVO> update(@PathVariable Long id, @Valid @RequestBody StoreDTO dto) {
        return Result.ok(storeService.update(id, dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "门店详情")
    public Result<StoreVO> getById(@PathVariable Long id) {
        return Result.ok(storeService.getById(id));
    }

    @GetMapping
    @Operation(summary = "门店列表")
    public Result<List<StoreVO>> getList() {
        return Result.ok(storeService.getList());
    }

    @PutMapping("/{id}/enable")
    @Operation(summary = "启用门店")
    public Result<Void> enable(@PathVariable Long id) {
        storeService.enable(id);
        return Result.ok();
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "停用门店")
    public Result<Void> disable(@PathVariable Long id) {
        storeService.disable(id);
        return Result.ok();
    }
}
