package com.pet.module.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "运营大屏数据")
public class DashboardVO implements Serializable {

    @Schema(description = "今日销售额")
    private BigDecimal todaySales;

    @Schema(description = "今日订单数")
    private Long todayOrders;

    @Schema(description = "今日预约数")
    private Long todayBookings;

    @Schema(description = "当前寄养中数量")
    private Integer fosteringCount;

    @Schema(description = "活体销量排行")
    private List<RankItem> livePetSalesRank;

    @Schema(description = "热门服务Top5")
    private List<RankItem> topServices;

    @Schema(description = "近期订单(最新5条)")
    private List<RecentOrder> recentOrders;

    @Data
    @Schema(description = "排行项")
    public static class RankItem implements Serializable {
        @Schema(description = "名称")
        private String name;
        @Schema(description = "数量/销量")
        private Integer count;
        @Schema(description = "金额")
        private BigDecimal amount;
    }

    @Data
    @Schema(description = "近期订单摘要")
    public static class RecentOrder implements Serializable {
        @Schema(description = "订单号")
        private String orderNo;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "状态")
        private Integer status;
        @Schema(description = "创建时间")
        private String createTime;
    }
}
