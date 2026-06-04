package com.pet.module.dashboard.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.Result;
import com.pet.module.dashboard.service.DashboardService;
import com.pet.module.dashboard.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "运营大屏")
@RestController
@RequestMapping("/v1/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "运营大屏综合数据")
    @RequirePermission("dashboard:view")
    public Result<DashboardVO> getDashboard() {
        return Result.ok(dashboardService.getStats());
    }
}
