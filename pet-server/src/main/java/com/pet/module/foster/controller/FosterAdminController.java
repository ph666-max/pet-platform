package com.pet.module.foster.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.PageVO;
import com.pet.common.vo.Result;
import com.pet.module.foster.dto.FosterLogDTO;
import com.pet.module.foster.dto.FosterQueryDTO;
import com.pet.module.foster.service.FosterLogService;
import com.pet.module.foster.service.FosterService;
import com.pet.module.foster.vo.FosterAdminVO;
import com.pet.module.foster.vo.FosterDetailVO;
import com.pet.module.foster.vo.FosterLogVO;
import com.pet.module.foster.vo.FosterReportVO;
import com.pet.module.foster.vo.FosterSettlementVO;
import com.pet.module.store.service.EmployeeService;
import com.pet.module.store.vo.EmployeeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "寄养管理后台")
@RestController
@RequestMapping("/v1/admin/foster")
@RequiredArgsConstructor
@RequirePermission("foster:view")
public class FosterAdminController {

    private final FosterService fosterService;
    private final FosterLogService fosterLogService;
    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "寄养记录分页查询")
    public Result<PageVO<FosterAdminVO>> query(@Valid FosterQueryDTO dto, HttpServletRequest request) {
        // 数据权限：员工只能查看本门店数据
        String role = (String) request.getAttribute("role");
        if ("employee".equals(role)) {
            Long userId = (Long) request.getAttribute("userId");
            EmployeeVO emp = employeeService.getByUserId(userId);
            if (emp != null) {
                dto.setStoreId(emp.getStoreId());
            }
        }
        return Result.ok(fosterService.adminQuery(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "寄养记录详情")
    public Result<FosterDetailVO> getDetail(@PathVariable Long id) {
        return Result.ok(fosterService.getDetailWithLogs(null, id));
    }

    @GetMapping("/report")
    @Operation(summary = "寄养报表")
    @RequirePermission("finance:view")
    public Result<FosterReportVO> getReport() {
        return Result.ok(fosterService.getFosterReport());
    }

    @GetMapping("/{id}/logs")
    @Operation(summary = "查询寄养日志（员工/管理员）")
    public Result<java.util.List<FosterLogVO>> getLogs(@PathVariable Long id) {
        return Result.ok(fosterLogService.getLogsByRecordId(id));
    }

    @PostMapping("/{id}/logs")
    @Operation(summary = "录入寄养日志（员工/管理员）")
    public Result<FosterLogVO> createLog(@PathVariable Long id,
                                          @Valid @RequestBody FosterLogDTO dto,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long employeeId = null;
        if (userId != null) {
            try {
                EmployeeVO emp = employeeService.getByUserId(userId);
                if (emp != null) employeeId = emp.getId();
            } catch (Exception ignored) {}
        }
        return Result.ok(fosterLogService.createLogAsStaff(id, dto, employeeId));
    }

    @GetMapping("/{id}/settle-preview")
    @Operation(summary = "结算费用预览（只读）")
    public Result<FosterSettlementVO> previewSettle(@PathVariable Long id) {
        return Result.ok(fosterService.previewSettlement(id));
    }

    @PostMapping("/{id}/settle-confirm")
    @Operation(summary = "确认结算（创建寄养订单，发送账单给用户）")
    public Result<FosterSettlementVO> confirmSettle(@PathVariable Long id) {
        return Result.ok(fosterService.confirmSettlement(id));
    }
}
