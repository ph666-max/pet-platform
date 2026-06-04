package com.pet.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("cart_items")
@Data
public class CartItem {

    private Long id;

    private Long userId;

    private Long productId;

    private Long skuId;

    private Integer quantity;

    /** 0未选中 1选中 */
    private Integer checked;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
