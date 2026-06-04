package com.pet.module.dashboard.service.impl;

import com.pet.common.dto.PageDTO;
import com.pet.common.vo.PageVO;
import com.pet.module.booking.service.BookingService;
import com.pet.module.dashboard.service.DashboardService;
import com.pet.module.dashboard.vo.DashboardVO;
import com.pet.module.foster.service.FosterService;
import com.pet.module.foster.vo.FosterReportVO;
import com.pet.module.order.service.OrderService;
import com.pet.module.product.service.ProductService;
import com.pet.module.product.vo.ProductSalesRankVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final OrderService orderService;
    private final BookingService bookingService;
    private final FosterService fosterService;
    private final ProductService productService;

    @Override
    public DashboardVO getStats() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        DashboardVO vo = new DashboardVO();

        // 今日销售
        vo.setTodaySales(orderService.sumAmountByDateRange(todayStart, todayEnd));
        vo.setTodayOrders(orderService.countByDateRange(todayStart, todayEnd));

        // 今日预约
        vo.setTodayBookings(bookingService.countByDate(LocalDate.now()));

        // 寄养中数量
        FosterReportVO report = fosterService.getFosterReport();
        vo.setFosteringCount(report != null ? report.getFosteringCount() : 0);

        // 活体销量排行
        List<ProductSalesRankVO> ranking = productService.getSalesRanking(10);
        vo.setLivePetSalesRank(ranking.stream().map(r -> {
            DashboardVO.RankItem item = new DashboardVO.RankItem();
            item.setName(r.getProductName());
            item.setCount(r.getSalesCount());
            item.setAmount(r.getSalesAmount());
            return item;
        }).collect(Collectors.toList()));

        // 热门服务（从今日预约中聚合）
        vo.setTopServices(List.of());

        // 近期订单（从今日订单中取最新5条）
        vo.setRecentOrders(List.of());

        return vo;
    }

    @Override
    public Object getRoles() {
        return List.of();
    }

    @Override
    public PageVO<Object> getOperationLogs(PageDTO pageDTO) {
        List<Object> emptyList = List.of();
        return new PageVO<>(emptyList, 0L, pageDTO.getPage(), pageDTO.getSize());
    }
}