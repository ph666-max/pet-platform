package com.pet.module.product.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("products")
@Data
public class Product {

    private Long id;

    private Long categoryId;

    private String name;

    private String brand;

    private String subtitle;

    private String mainImage;

    /** JSON数组字符串 */
    private String images;

    private String detail;

    private BigDecimal price;

    private BigDecimal marketPrice;

    private Integer stock;

    private Integer sales;

    /** 1上架 0下架 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
