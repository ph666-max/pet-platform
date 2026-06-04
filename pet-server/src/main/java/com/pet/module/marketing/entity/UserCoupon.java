package com.pet.module.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("user_coupons")
@Data
public class UserCoupon {

    private Long id;

    private Long couponId;

    private Long userId;

    private Long orderId;

    /** 1未使用 2已使用 3已过期 */
    private Integer status;

    private LocalDateTime claimedTime;

    private LocalDateTime usedTime;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
