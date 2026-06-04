package com.pet.module.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("coupons")
@Data
public class Coupon {

    private Long id;

    private String name;

    private Integer type;

    @TableField("min_amount")
    private BigDecimal threshold;

    @TableField("discount_value")
    private BigDecimal amount;

    @TableField("total_count")
    private Integer total;

    @TableField("used_count")
    private Integer claimed;

    private Integer used;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
