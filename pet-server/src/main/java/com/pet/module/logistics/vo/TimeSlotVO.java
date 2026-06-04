package com.pet.module.logistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "配送时段响应")
public class TimeSlotVO {

    @Schema(description = "时段", example = "09:00-11:00")
    private String slot;

    @Schema(description = "是否可用")
    private Boolean available;
}
