package com.pet.module.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "服务预约请求参数")
public class BookingCreateDTO implements Serializable {

    @NotNull(message = "门店ID不能为空")
    @Schema(description = "门店ID", example = "1")
    private Long storeId;

    @Schema(description = "宠物ID", example = "1")
    private Long petId;

    @NotNull(message = "服务类型不能为空")
    @Schema(description = "服务类型", example = "1")
    private String serviceType;

    @NotNull(message = "预约日期不能为空")
    @Schema(description = "预约日期", example = "2026-05-25")
    private LocalDate bookingDate;

    @NotNull(message = "时段开始不能为空")
    @Schema(description = "时段开始", example = "09:00")
    private String timeStart;

    @NotNull(message = "时段结束不能为空")
    @Schema(description = "时段结束", example = "11:00")
    private String timeEnd;
}
