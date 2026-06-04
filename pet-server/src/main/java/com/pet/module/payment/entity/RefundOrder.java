package com.pet.module.payment.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("refund_orders")
@Data
public class RefundOrder {

    private Long id;

    private Long orderId;

    private Long userId;

    private BigDecimal amount;

    private String reason;

    /** 10待审核 20已通过 30已拒绝 40退款成功 */
    private Integer status;

    private String transactionId;

    /** 管理员审核备注 */
    private String adminRemark;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
