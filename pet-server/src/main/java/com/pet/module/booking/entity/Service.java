package com.pet.module.booking.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("services")
@Data
public class Service {

    private Long id;

    private String name;

    private String description;

    private String type;

    private BigDecimal price;

    private Integer duration;

    private String images;

    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
