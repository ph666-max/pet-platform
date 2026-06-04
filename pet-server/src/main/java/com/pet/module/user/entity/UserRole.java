package com.pet.module.user.entity;

import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("user_roles")
@Data
public class UserRole {

    private Long userId;

    private Long roleId;
}
