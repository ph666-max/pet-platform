package com.pet.module.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import java.time.LocalTime;

@TableName("schedule_templates")
@Data
public class ScheduleTemplate {

    private Long id;

    private Long storeId;

    private Long employeeId;

    private Integer serviceType;

    private Integer dayOfWeek;

    private LocalTime timeStart;

    private LocalTime timeEnd;

    private Integer maxCapacity;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
