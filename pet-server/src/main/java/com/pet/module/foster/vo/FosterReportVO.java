package com.pet.module.foster.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "寄养报表数据")
public class FosterReportVO {

    @Schema(description = "当前寄养中数量")
    private Integer fosteringCount;

    @Schema(description = "本月入住总数")
    private Integer monthlyCheckinCount;

    @Schema(description = "本月营收总额")
    private BigDecimal monthlyRevenue;

    @Schema(description = "门店对比数据")
    private List<StoreReportItem> storeReports;

    @Data
    @Schema(description = "门店报表明细")
    public static class StoreReportItem {

        @JsonFormat(shape = JsonFormat.Shape.STRING)
        @Schema(description = "门店ID")
        private Long storeId;

        @Schema(description = "门店名称")
        private String storeName;

        @Schema(description = "当前寄养中数量")
        private Integer fosteringCount;

        @Schema(description = "本月营收")
        private BigDecimal monthlyRevenue;
    }
}
