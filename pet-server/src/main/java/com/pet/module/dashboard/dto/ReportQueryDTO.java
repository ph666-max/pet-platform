package com.pet.module.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "报表查询请求参数")
public class ReportQueryDTO implements Serializable {

    @Schema(description = "开始日期")
    private LocalDate dateFrom;

    @Schema(description = "结束日期")
    private LocalDate dateTo;

    @Schema(description = "门店ID")
    private Long storeId;

    @Schema(description = "报表类型: orders/revenue/bookings/employee")
    private String reportType;
}
