package com.pet.module.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Schema(description = "认证响应")
public class AuthVO implements Serializable {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "JWT Token")
    private String token;

    @Schema(description = "用户角色")
    private String role;

    @Schema(description = "权限列表")
    private List<String> permissions;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "门店ID（员工角色）")
    private Long storeId;

    @Schema(description = "门店名称（员工角色）")
    private String storeName;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "员工ID（员工角色）")
    private Long employeeId;

    @Schema(description = "员工编号（员工角色，如 EMP-2026-001）")
    private String employeeNo;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "资质描述（员工角色）")
    private String qualification;

    @Schema(description = "工作状态: 1在岗 2休息 3请假（员工角色）")
    private Integer workStatus;
}
