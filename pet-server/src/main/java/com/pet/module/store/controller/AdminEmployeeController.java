package com.pet.module.store.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.PageVO;
import com.pet.common.vo.Result;
import com.pet.module.store.service.EmployeeService;
import com.pet.module.store.vo.EmployeeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理后台-员工管理")
@RestController
@RequestMapping("/v1/admin/employees")
@RequiredArgsConstructor
public class AdminEmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "全平台员工列表")
    @RequirePermission("employee:view")
    public Result<PageVO<EmployeeVO>> list() {
        List<EmployeeVO> all = employeeService.getAll();
        return Result.ok(new PageVO<>(all, all.size(), 1, Math.max(all.size(), 1)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "员工详情")
    @RequirePermission("employee:view")
    public Result<EmployeeVO> detail(@PathVariable Long id) {
        return Result.ok(employeeService.getByIdAny(id));
    }
}
