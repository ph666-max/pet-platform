package com.pet.module.store.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "角色创建请求参数")
public class RoleCreateDTO implements Serializable {

    @NotBlank(message = "角色名称不能为空")
    @Schema(description = "角色名称", example = "运营专员")
    private String name;

    @NotEmpty(message = "权限列表不能为空")
    @Schema(description = "权限编码列表", example = "[\"product:view\",\"order:view\"]")
    private List<String> permissions;

    @Schema(description = "状态 1启用 0禁用", example = "1")
    private Integer status;
}
