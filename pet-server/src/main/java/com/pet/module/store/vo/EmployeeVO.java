package com.pet.module.store.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "员工详情响应")
public class EmployeeVO extends BaseVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "关联用户ID")
    private Long userId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "所属门店ID")
    private Long storeId;

    @Schema(description = "员工编号(如 EMP-2026-001)")
    private String employeeNo;

    @Schema(description = "员工姓名")
    private String name;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "资质描述")
    private String qualification;

    @Schema(description = "工作状态: 1在岗 2休息 3请假")
    private Integer workStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
