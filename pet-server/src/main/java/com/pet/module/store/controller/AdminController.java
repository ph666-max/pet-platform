package com.pet.module.store.controller;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.vo.Result;
import com.pet.common.vo.PageVO;
import com.pet.common.dto.PageDTO;
import com.pet.module.order.dto.AdminOrderQueryDTO;
import com.pet.module.order.service.OrderService;
import com.pet.module.order.vo.OrderVO;
import com.pet.module.store.service.StoreService;
import com.pet.module.store.vo.StoreVO;
import com.pet.module.product.service.ProductService;
import com.pet.module.product.vo.ProductVO;
import com.pet.module.dashboard.service.DashboardService;
import com.pet.module.dashboard.vo.DashboardVO;
import com.pet.module.dashboard.service.ReportService;
import com.pet.module.dashboard.vo.ReportRowVO;
import com.pet.module.dashboard.dto.ReportQueryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DashboardService dashboardService;
    private final OrderService orderService;
    private final ProductService productService;
    private final StoreService storeService;
    private final ReportService reportService;

    @GetMapping("/products")
    @RequirePermission("product:view")
    public Result<PageVO<ProductVO>> getProductList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.ok(productService.getPage(page, size, null, categoryId, null, null, status, null, null, null));
    }

    @GetMapping("/stores")
    @RequirePermission("store:view")
    public Result<List<StoreVO>> getStoreList() {
        return Result.ok(storeService.getList());
    }

    @GetMapping("/finance/summary")
    @RequirePermission("finance:view")
    public Result<DashboardVO> getFinanceSummary() {
        return Result.ok(dashboardService.getStats());
    }

    @GetMapping("/finance/orders")
    @RequirePermission("finance:view")
    public Result<PageVO<OrderVO>> getFinanceOrders(AdminOrderQueryDTO dto) {
        return Result.ok(orderService.queryAdminOrders(dto));
    }

    @GetMapping("/system/roles")
    @RequirePermission("system:role")
    public Result<?> getRoles() {
        return Result.ok(dashboardService.getRoles());
    }

    @GetMapping("/system/logs")
    @RequirePermission("system:log")
    public Result<?> getOperationLogs(PageDTO pageDTO) {
        return Result.ok(dashboardService.getOperationLogs(pageDTO));
    }

    @GetMapping("/finance/overview")
    @RequirePermission("finance:view")
    public Result<?> getFinanceOverview(
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusDays(30).toLocalDate().atStartOfDay();
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        ReportQueryDTO dto = new ReportQueryDTO();
        dto.setDateFrom(startDate != null ? startDate : LocalDateTime.now().minusDays(30).toLocalDate());
        dto.setDateTo(endDate != null ? endDate : LocalDate.now());

        List<ReportRowVO> revenueRows = reportService.exportRevenue(dto);
        List<Map<String, Object>> result = new ArrayList<>();

        if (!revenueRows.isEmpty()) {
            ReportRowVO row = revenueRows.get(0);
            BigDecimal total = row.getTotalAmount() != null ? row.getTotalAmount() : BigDecimal.ZERO;
            BigDecimal retail = row.getRetailAmount() != null ? row.getRetailAmount() : BigDecimal.ZERO;
            BigDecimal service = row.getServiceAmount() != null ? row.getServiceAmount() : BigDecimal.ZERO;
            BigDecimal foster = row.getFosterAmount() != null ? row.getFosterAmount() : BigDecimal.ZERO;

            if (retail.compareTo(BigDecimal.ZERO) > 0) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("category", "零售");
                item.put("orders", 0);
                item.put("amount", retail);
                item.put("ratio", total.compareTo(BigDecimal.ZERO) > 0 ? retail.multiply(new BigDecimal("100")).divide(total, 1, RoundingMode.HALF_UP) + "%" : "0%");
                result.add(item);
            }
            if (service.compareTo(BigDecimal.ZERO) > 0) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("category", "服务");
                item.put("orders", 0);
                item.put("amount", service);
                item.put("ratio", total.compareTo(BigDecimal.ZERO) > 0 ? service.multiply(new BigDecimal("100")).divide(total, 1, RoundingMode.HALF_UP) + "%" : "0%");
                result.add(item);
            }
            if (foster.compareTo(BigDecimal.ZERO) > 0) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("category", "寄养");
                item.put("orders", 0);
                item.put("amount", foster);
                item.put("ratio", total.compareTo(BigDecimal.ZERO) > 0 ? foster.multiply(new BigDecimal("100")).divide(total, 1, RoundingMode.HALF_UP) + "%" : "0%");
                result.add(item);
            }
        }

        return Result.ok(result);
    }
}
