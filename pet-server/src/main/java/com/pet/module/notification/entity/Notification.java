package com.pet.module.notification.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("notifications")
@Data
public class Notification {

    private Long id;

    private Long userId;

    private String title;

    private String content;

    /** 1订单通知 2预约通知 3系统通知 */
    private Integer type;

    /** 0未读 1已读 */
    private Integer readStatus;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
