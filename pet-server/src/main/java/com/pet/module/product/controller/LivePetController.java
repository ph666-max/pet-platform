package com.pet.module.product.controller;

import com.pet.common.vo.PageVO;
import com.pet.common.vo.Result;
import com.pet.module.product.dto.LivePetDTO;
import com.pet.module.product.service.LivePetService;
import com.pet.module.product.vo.LivePetVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "活体宠物接口")
@RestController
@RequestMapping("/v1/live-pets")
@RequiredArgsConstructor
public class LivePetController {

    private final LivePetService livePetService;

    @Operation(summary = "活体分页列表")
    @GetMapping
    public Result<PageVO<LivePetVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String species) {
        return Result.ok(livePetService.getPage(page, size, name, storeId, species));
    }

    @Operation(summary = "活体详情")
    @GetMapping("/{id}")
    public Result<LivePetVO> detail(@PathVariable Long id) {
        return Result.ok(livePetService.getDetail(id));
    }

    @Operation(summary = "新增活体")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody LivePetDTO dto) {
        livePetService.create(dto);
        return Result.ok();
    }

    @Operation(summary = "编辑活体")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody LivePetDTO dto) {
        livePetService.update(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除活体")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        livePetService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "活体上下架")
    @PostMapping("/{id}/shelve")
    public Result<Void> shelve(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        livePetService.shelve(id, body.get("status"));
        return Result.ok();
    }
}
