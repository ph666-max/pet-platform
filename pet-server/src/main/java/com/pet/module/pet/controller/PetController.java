package com.pet.module.pet.controller;

import com.pet.common.vo.Result;
import com.pet.module.pet.dto.PetDTO;
import com.pet.module.pet.service.PetService;
import com.pet.module.pet.vo.PetVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "宠物档案接口")
@RestController
@RequestMapping("/v1/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @Operation(summary = "获取当前用户宠物列表")
    @GetMapping
    public Result<List<PetVO>> list(@RequestAttribute("userId") Long userId) {
        return Result.ok(petService.getUserPets(userId));
    }

    @Operation(summary = "获取宠物详情")
    @GetMapping("/{id}")
    public Result<PetVO> detail(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        return Result.ok(petService.getPetById(userId, id));
    }

    @Operation(summary = "新增宠物")
    @PostMapping
    public Result<PetVO> create(@RequestAttribute("userId") Long userId, @Valid @RequestBody PetDTO dto) {
        return Result.ok(petService.createPet(userId, dto));
    }

    @Operation(summary = "编辑宠物")
    @PutMapping("/{id}")
    public Result<PetVO> update(@RequestAttribute("userId") Long userId, @PathVariable Long id,
                                @Valid @RequestBody PetDTO dto) {
        return Result.ok(petService.updatePet(userId, id, dto));
    }

    @Operation(summary = "删除宠物")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        petService.deletePet(userId, id);
        return Result.ok();
    }
}
