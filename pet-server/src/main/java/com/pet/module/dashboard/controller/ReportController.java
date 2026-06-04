package com.pet.module.dashboard.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.Result;
import com.pet.module.dashboard.dto.ReportQueryDTO;
import com.pet.module.dashboard.service.ReportService;
import com.pet.module.dashboard.vo.ReportRowVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@Tag(name = "报表导出")
@RestController
@RequestMapping("/v1/admin/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/orders")
    @Operation(summary = "订单报表导出")
    @RequirePermission("report:export")
    public void exportOrders(ReportQueryDTO dto, HttpServletResponse response) throws IOException {
        List<ReportRowVO> data = reportService.exportOrders(dto);
        reportService.writeExcel("订单报表", data, response);
    }

    @GetMapping("/revenue")
    @Operation(summary = "营收报表导出")
    @RequirePermission("report:export")
    public void exportRevenue(ReportQueryDTO dto, HttpServletResponse response) throws IOException {
        List<ReportRowVO> data = reportService.exportRevenue(dto);
        reportService.writeExcel("营收报表", data, response);
    }

    @GetMapping("/bookings")
    @Operation(summary = "预约报表导出")
    @RequirePermission("report:export")
    public void exportBookings(ReportQueryDTO dto, HttpServletResponse response) throws IOException {
        List<ReportRowVO> data = reportService.exportBookings(dto);
        reportService.writeExcel("预约报表", data, response);
    }

    @GetMapping("/employee-performance")
    @Operation(summary = "员工业绩报表导出")
    @RequirePermission("report:export")
    public void exportEmployeePerformance(ReportQueryDTO dto, HttpServletResponse response) throws IOException {
        List<ReportRowVO> data = reportService.exportEmployeePerformance(dto);
        reportService.writeExcel("员工业绩报表", data, response);
    }
}
