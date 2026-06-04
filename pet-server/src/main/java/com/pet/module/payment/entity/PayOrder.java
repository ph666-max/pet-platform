package com.pet.module.payment.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("pay_orders")
@Data
public class PayOrder {

    private Long id;

    private String payNo;

    private Long orderId;

    private Long userId;

    private BigDecimal amount;

    private Integer payType;

    private Integer status;

    private String transactionId;

    private LocalDateTime payTime;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
