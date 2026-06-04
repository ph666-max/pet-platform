package com.pet.module.pet.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("pets")
@Data
public class Pet {

    private Long id;

    private Long userId;

    private String name;

    private String species;

    private String breed;

    private Integer gender;

    private LocalDate birthday;

    private BigDecimal weight;

    private String avatar;

    private String vaccineHistory;

    private String allergyHistory;

    private String remark;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
