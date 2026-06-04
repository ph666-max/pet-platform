package com.pet.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("order_items")
@Data
public class OrderItem {

    private Long id;

    private Long orderId;

    private Long productId;

    private Long skuId;

    private String productName;

    private String productImage;

    private String skuSpecs;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal subtotal;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;
}
