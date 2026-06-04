package com.pet.module.product.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("skus")
@Data
public class Sku {

    private Long id;

    private Long productId;

    private String skuCode;

    /** JSON字符串 {"颜色":"白色","尺寸":"M"} */
    private String specs;

    private BigDecimal price;

    private Integer stock;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
