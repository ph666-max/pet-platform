package com.pet.module.dashboard.service.impl;

import com.alibaba.excel.EasyExcel;
import com.pet.module.booking.service.BookingService;
import com.pet.module.dashboard.dto.ReportQueryDTO;
import com.pet.module.dashboard.service.ReportService;
import com.pet.module.dashboard.vo.ReportRowVO;
import com.pet.module.foster.service.FosterService;
import com.pet.module.foster.vo.FosterReportVO;
import com.pet.module.order.service.OrderService;
import com.pet.module.order.vo.OrderVO;
import com.pet.module.store.service.EmployeeService;
import com.pet.module.store.vo.EmployeeVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderService orderService;
    private final BookingService bookingService;
    private final FosterService fosterService;
    private final EmployeeService employeeService;

    private static final int MAX_EXPORT_ROWS = 10000;
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<ReportRowVO> exportOrders(ReportQueryDTO dto) {
        LocalDateTime start = dto.getDateFrom() != null
                ? dto.getDateFrom().atStartOfDay()
                : LocalDateTime.now().minusDays(30).toLocalDate().atStartOfDay();
        LocalDateTime end = dto.getDateTo() != null
                ? dto.getDateTo().atTime(LocalTime.MAX)
                : LocalDateTime.now();

        List<OrderVO> orders = orderService.getAllByDateRange(start, end, MAX_EXPORT_ROWS);
        List<ReportRowVO> rows = new ArrayList<>();
        for (OrderVO o : orders) {
            ReportRowVO row = new ReportRowVO();
            row.setOrderNo(o.getOrderNo());
            row.setAmount(o.getPayAmount());
            row.setStatusDesc(getStatusDesc(o.getStatus()));
            row.setCreateTime(o.getCreateTime() != null ? o.getCreateTime().format(DT_FMT) : null);
            row.setDeliveryDate(o.getDeliveryDate() != null ? o.getDeliveryDate().toString() : null);
            rows.add(row);
        }
        return rows;
    }

    @Override
    public List<ReportRowVO> exportRevenue(ReportQueryDTO dto) {
        LocalDateTime start = dto.getDateFrom() != null
                ? dto.getDateFrom().atStartOfDay()
                : LocalDateTime.now().minusDays(30).toLocalDate().atStartOfDay();
        LocalDateTime end = dto.getDateTo() != null
                ? dto.getDateTo().atTime(LocalTime.MAX)
                : LocalDateTime.now();

        List<OrderVO> orders = orderService.getAllByDateRange(start, end, MAX_EXPORT_ROWS);
        BigDecimal retailTotal = BigDecimal.ZERO;
        BigDecimal serviceTotal = BigDecimal.ZERO;
        BigDecimal fosterTotal = BigDecimal.ZERO;

        for (OrderVO o : orders) {
            BigDecimal amt = o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO;
            if (o.getType() == 1) retailTotal = retailTotal.add(amt);
            else if (o.getType() == 2) serviceTotal = serviceTotal.add(amt);
            else if (o.getType() == 3) fosterTotal = fosterTotal.add(amt);
        }

        List<ReportRowVO> rows = new ArrayList<>();
        ReportRowVO row = new ReportRowVO();
        row.setDateStr(start.toLocalDate() + " ~ " + end.toLocalDate());
        row.setRetailAmount(retailTotal);
        row.setServiceAmount(serviceTotal);
        row.setFosterAmount(fosterTotal);
        row.setTotalAmount(retailTotal.add(serviceTotal).add(fosterTotal));
        rows.add(row);
        return rows;
    }

    @Override
    public List<ReportRowVO> exportBookings(ReportQueryDTO dto) {
        java.time.LocalDate date = dto.getDateFrom() != null
                ? dto.getDateFrom()
                : java.time.LocalDate.now();
        Long count = bookingService.countByDate(date);
        List<ReportRowVO> rows = new ArrayList<>();
        ReportRowVO row = new ReportRowVO();
        row.setDateStr(date.toString());
        row.setBookingId("预约数: " + count);
        rows.add(row);
        return rows;
    }

    @Override
    public List<ReportRowVO> exportEmployeePerformance(ReportQueryDTO dto) {
        List<EmployeeVO> employees = employeeService.getAll();
        List<ReportRowVO> rows = new ArrayList<>();
        for (EmployeeVO emp : employees) {
            ReportRowVO row = new ReportRowVO();
            row.setEmployeeName(emp.getName());
            row.setStoreName(String.valueOf(emp.getStoreId()));
            row.setServiceCount(0);
            row.setFosterCount(0);
            rows.add(row);
        }
        return rows;
    }

    @Override
    public void writeExcel(String fileName, List<ReportRowVO> data, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encodedFileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ReportRowVO.class).sheet("报表").doWrite(data);
    }

    private String getStatusDesc(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 10 -> "待支付";
            case 20 -> "待发货/待到店";
            case 30 -> "运输中/服务中";
            case 40 -> "待评价";
            case 50 -> "已完成";
            case 99 -> "已取消";
            default -> "未知";
        };
    }
}
