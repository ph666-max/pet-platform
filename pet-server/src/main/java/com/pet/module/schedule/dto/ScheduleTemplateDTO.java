package com.pet.module.schedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalTime;

@Data
@Schema(description = "排班模板创建/编辑请求")
public class ScheduleTemplateDTO implements Serializable {

    @NotNull(message = "门店ID不能为空")
    @Schema(description = "门店ID")
    private Long storeId;

    @NotNull(message = "员工ID不能为空")
    @Schema(description = "员工ID")
    private Long employeeId;

    @NotNull(message = "服务类型不能为空")
    @Schema(description = "服务类型: 1美容 2洗澡 3寄养 4医疗")
    private Integer serviceType;

    @NotNull(message = "星期几不能为空")
    @Schema(description = "星期几: 1周一 2周二 ... 7周日")
    private Integer dayOfWeek;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间", example = "09:00")
    private LocalTime timeStart;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间", example = "11:00")
    private LocalTime timeEnd;

    @Schema(description = "最大容量", example = "5")
    private Integer maxCapacity;
}
