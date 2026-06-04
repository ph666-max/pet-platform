package com.pet.module.product.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("live_pets")
@Data
public class LivePet {

    private Long id;

    private Long productId;

    private Long storeId;

    private String name;

    private String species;

    private String breed;

    private Integer gender;

    private LocalDate birthday;

    private String chipNo;

    private String bloodlineCert;

    private String healthStatus;

    private String vaccineHistory;

    private String videoUrl;

    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
