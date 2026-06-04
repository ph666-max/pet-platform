package com.pet.module.store.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("stores")
@Data
public class Store {

    private Long id;

    private String name;

    private String address;

    private String phone;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String businessHours;

    private String logo;

    private String description;

    private String announcement;

    /** 1启用 0停用 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
