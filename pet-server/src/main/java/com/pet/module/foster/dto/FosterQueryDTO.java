package com.pet.module.foster.dto;

import com.pet.common.dto.PageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "寄养记录管理后台查询参数")
public class FosterQueryDTO extends PageDTO {

    @Schema(description = "门店ID")
    private Long storeId;

    @Schema(description = "状态: 10待入住 20寄养中 30已退房 40待结算 50已完成 99已取消")
    private Integer status;

    @Schema(description = "入住日期起")
    private LocalDate checkInDateFrom;

    @Schema(description = "入住日期止")
    private LocalDate checkInDateTo;
}
