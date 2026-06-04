package com.pet.module.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("schedule_instances")
@Data
public class ScheduleInstance {

    private Long id;

    private Long templateId;

    private Long storeId;

    private Integer serviceType;

    private LocalDate date;

    private String timeStart;

    private String timeEnd;

    private Integer currentBookings;

    private Integer maxCapacity;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
