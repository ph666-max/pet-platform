package com.pet.module.review.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("reviews")
@Data
public class Review {

    private Long id;

    private Long orderId;

    private Long userId;

    private Long productId;

    private Long bookingId;

    private Integer rating;

    private String content;

    private String images;

    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
