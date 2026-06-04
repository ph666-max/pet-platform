package com.pet.module.store.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
@TableName("employees")
@Data
public class Employee {

    private Long id;

    private Long userId;

    private Long storeId;

    /** 员工编号(如 EMP-2026-001) */
    private String employeeNo;

    private String name;

    private String phone;

    /** 资质描述(如:高级美容师,持证驯犬师) */
    private String qualification;

    /** 1在岗 2休息 3请假 */
    private Integer workStatus;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
