package com.pet.module.store.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.Result;
import com.pet.module.store.dto.RoleCreateDTO;
import com.pet.module.store.service.RoleService;
import com.pet.module.store.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/v1/admin/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @RequirePermission("system:role")
    @PostMapping
    @Operation(summary = "创建角色")
    public Result<RoleVO> create(@Valid @RequestBody RoleCreateDTO dto) {
        return Result.ok(roleService.create(dto));
    }

    @RequirePermission("system:role")
    @PutMapping("/{id}")
    @Operation(summary = "修改角色")
    public Result<RoleVO> update(@PathVariable Long id, @Valid @RequestBody RoleCreateDTO dto) {
        return Result.ok(roleService.update(id, dto));
    }

    @RequirePermission("system:role")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }

    @RequirePermission("system:role")
    @GetMapping
    @Operation(summary = "角色列表")
    public Result<List<RoleVO>> list() {
        return Result.ok(roleService.getAll());
    }

    @RequirePermission("system:role")
    @PostMapping("/{roleId}/assign/{adminId}")
    @Operation(summary = "分配角色给管理员")
    public Result<Void> assign(@PathVariable Long roleId, @PathVariable Long adminId) {
        roleService.assignRole(adminId, roleId);
        return Result.ok();
    }

    @RequirePermission("system:role")
    @DeleteMapping("/{roleId}/assign/{adminId}")
    @Operation(summary = "撤销管理员角色")
    public Result<Void> revoke(@PathVariable Long roleId, @PathVariable Long adminId) {
        roleService.revokeRole(adminId, roleId);
        return Result.ok();
    }
}
