package com.pet.module.order.dto;

import com.pet.common.dto.PageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理后台订单查询")
public class AdminOrderQueryDTO extends PageDTO {

    @Schema(description = "订单号（模糊）")
    private String orderNo;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "订单类型 1零售 2服务 3寄养")
    private Integer type;

    @Schema(description = "开始日期 yyyy-MM-dd")
    private String startDate;

    @Schema(description = "结束日期 yyyy-MM-dd")
    private String endDate;
}
