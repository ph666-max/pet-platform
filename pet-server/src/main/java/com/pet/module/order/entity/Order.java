package com.pet.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("orders")
@Data
public class Order {

    private Long id;

    private String orderNo;

    private Long userId;

    /** 1零售 2服务 3寄养 */
    private Integer type;

    /** 10待支付 20待发货/待到店 30运输中/服务中 40待评价 50已完成 99已取消 */
    private Integer status;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    private BigDecimal freightAmount;

    private BigDecimal discountAmount;

    private Long couponId;

    /** 收货地址快照JSON */
    private String addressSnapshot;

    private LocalDate deliveryDate;

    private String deliveryTimeSlot;

    private String remark;

    private LocalDateTime payTime;

    private LocalDateTime shipTime;

    private LocalDateTime receiveTime;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
