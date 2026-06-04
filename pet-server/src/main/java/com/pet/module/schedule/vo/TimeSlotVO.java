package com.pet.module.schedule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "时段详情响应")
public class TimeSlotVO {

    @Schema(description = "时段开始", example = "09:00")
    private String timeStart;

    @Schema(description = "时段结束", example = "11:00")
    private String timeEnd;

    @Schema(description = "最大容量")
    private Integer maxCapacity;

    @Schema(description = "当前预约数")
    private Integer currentBookings;

    @Schema(description = "是否可用")
    private Boolean available;
}
