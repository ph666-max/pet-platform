package com.pet.module.foster.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "寄养入住请求参数")
public class FosterCheckinDTO implements Serializable {

    @NotNull(message = "门店ID不能为空")
    @Schema(description = "门店ID", example = "1")
    private Long storeId;

    @NotNull(message = "宠物ID不能为空")
    @Schema(description = "宠物ID", example = "1")
    private Long petId;

    @NotNull(message = "入住日期不能为空")
    @Schema(description = "入住日期", example = "2026-05-25")
    private LocalDate checkInDate;

    @NotNull(message = "预计退房日期不能为空")
    @Schema(description = "预计退房日期", example = "2026-06-01")
    private LocalDate expectedCheckOutDate;

    @NotNull(message = "日租金不能为空")
    @Schema(description = "日租金", example = "128.00")
    private BigDecimal dailyFee;
}
