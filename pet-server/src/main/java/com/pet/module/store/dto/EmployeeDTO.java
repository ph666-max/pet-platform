package com.pet.module.store.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "员工新增/编辑请求参数")
public class EmployeeDTO implements Serializable {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "关联用户ID")
    private Long userId;

    @NotBlank(message = "员工姓名不能为空")
    @Schema(description = "员工姓名", example = "张三")
    private String name;

    @Schema(description = "联系电话", example = "13800138000")
    private String phone;

    @Schema(description = "资质描述", example = "高级美容师")
    private String qualification;

    @Schema(description = "工作状态: 1在岗 2休息 3请假", example = "1")
    private Integer workStatus;
}
