package com.pet.module.foster.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("foster_records")
@Data
public class FosterRecord {

    private Long id;

    private Long orderId;

    private Long userId;

    private Long storeId;

    private Long petId;

    @TableField("checkin_date")
    private LocalDate checkInDate;

    @TableField("checkout_date_planned")
    private LocalDate expectedCheckOutDate;

    @TableField("checkout_date_actual")
    private LocalDate actualCheckOutDate;

    @TableField("daily_rate")
    private BigDecimal dailyFee;

    @TableField("total_amount")
    private BigDecimal totalFee;

    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
