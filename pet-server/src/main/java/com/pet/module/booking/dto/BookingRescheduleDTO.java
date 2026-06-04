package com.pet.module.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "预约改期请求参数")
public class BookingRescheduleDTO implements Serializable {

    @NotNull(message = "新预约日期不能为空")
    @Schema(description = "新预约日期", example = "2026-05-26")
    private LocalDate newDate;

    @NotBlank(message = "新时段开始不能为空")
    @Schema(description = "新时段开始", example = "14:00")
    private String newTimeStart;

    @NotBlank(message = "新时段结束不能为空")
    @Schema(description = "新时段结束", example = "16:00")
    private String newTimeEnd;
}
