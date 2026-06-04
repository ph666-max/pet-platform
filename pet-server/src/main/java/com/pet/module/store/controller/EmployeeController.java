package com.pet.module.store.controller;

import com.pet.common.vo.Result;
import com.pet.module.store.dto.EmployeeDTO;
import com.pet.module.store.service.EmployeeService;
import com.pet.module.store.vo.EmployeeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "员工管理")
@RestController
@RequestMapping("/v1/stores/{storeId}/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @Operation(summary = "新增员工")
    public Result<EmployeeVO> create(@PathVariable Long storeId, @Valid @RequestBody EmployeeDTO dto) {
        return Result.ok(employeeService.create(storeId, dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑员工")
    public Result<EmployeeVO> update(@PathVariable Long storeId, @PathVariable Long id,
                                     @Valid @RequestBody EmployeeDTO dto) {
        return Result.ok(employeeService.update(storeId, id, dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "员工详情")
    public Result<EmployeeVO> getById(@PathVariable Long storeId, @PathVariable Long id) {
        return Result.ok(employeeService.getById(storeId, id));
    }

    @GetMapping
    @Operation(summary = "门店员工列表")
    public Result<List<EmployeeVO>> getList(@PathVariable Long storeId) {
        return Result.ok(employeeService.getList(storeId));
    }

    @PutMapping("/{id}/work-status")
    @Operation(summary = "更新员工工作状态")
    public Result<Void> updateWorkStatus(@PathVariable Long storeId, @PathVariable Long id,
                                          @RequestParam Integer workStatus) {
        employeeService.updateWorkStatus(storeId, id, workStatus);
        return Result.ok();
    }
}
