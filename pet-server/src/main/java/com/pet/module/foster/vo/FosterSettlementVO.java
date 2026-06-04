package com.pet.module.foster.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "寄养退房结算费用明细")
public class FosterSettlementVO {

    @Schema(description = "日租金")
    private BigDecimal dailyFee;

    @Schema(description = "实际寄养天数")
    private Integer days;

    @Schema(description = "正常天数")
    private Integer normalDays;

    @Schema(description = "正常费用")
    private BigDecimal normalFee;

    @Schema(description = "超时天数")
    private Integer overtimeDays;

    @Schema(description = "超时费用（超时天数 × 日租金 × 1.5）")
    private BigDecimal overtimeFee;

    @Schema(description = "费用总额")
    private BigDecimal totalFee;
}
