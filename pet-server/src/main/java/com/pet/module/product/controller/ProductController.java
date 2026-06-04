package com.pet.module.product.controller;

import com.pet.common.vo.PageVO;
import com.pet.common.vo.Result;
import com.pet.module.product.dto.ProductDTO;
import com.pet.module.product.service.ProductService;
import com.pet.module.product.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商品接口")
@RestController
@RequestMapping("/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "商品分页列表")
    @GetMapping
    public Result<PageVO<ProductVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) java.util.List<Long> categoryIds,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) java.math.BigDecimal minPrice,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) String sort) {
        return Result.ok(productService.getPage(page, size, name, categoryId, categoryIds, brand, status, minPrice, maxPrice, sort));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> detail(@PathVariable Long id) {
        return Result.ok(productService.getDetail(id));
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody ProductDTO dto) {
        productService.create(dto);
        return Result.ok();
    }

    @Operation(summary = "编辑商品")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        productService.update(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "商品上下架")
    @PostMapping("/{id}/shelve")
    public Result<Void> shelve(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        productService.shelve(id, body.get("status"));
        return Result.ok();
    }
}
