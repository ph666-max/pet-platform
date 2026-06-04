package com.pet.module.store.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("roles")
@Data
public class Role {

    private Long id;

    private String name;

    /** 权限编码数组JSON: ["product:view","order:view"] */
    private String permissions;

    /** 1启用 0禁用 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
