package com.pet.module.logistics.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("delivery_templates")
@Data
public class DeliveryTemplate {

    private Long id;

    private String name;

    /** 1包邮 2按件数 3按重量 */
    private Integer type;

    private Integer firstUnit;

    private BigDecimal firstFee;

    private Integer continueUnit;

    private BigDecimal continueFee;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
