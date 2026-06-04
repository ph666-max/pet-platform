package com.pet.module.schedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "排班生成请求参数")
public class ScheduleGenerateDTO implements Serializable {

    @NotNull(message = "门店ID不能为空")
    @Schema(description = "门店ID", example = "1")
    private Long storeId;

    @NotNull(message = "服务类型不能为空")
    @Schema(description = "服务类型: 1美容 2洗澡 3寄养 4医疗", example = "1")
    private Integer serviceType;

    @NotNull(message = "开始日期不能为空")
    @Schema(description = "开始日期", example = "2026-05-25")
    private LocalDate dateFrom;

    @NotNull(message = "结束日期不能为空")
    @Schema(description = "结束日期", example = "2026-06-01")
    private LocalDate dateTo;
}
