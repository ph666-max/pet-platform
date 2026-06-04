package com.pet.module.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "地址请求参数")
public class AddressDTO implements Serializable {

    @NotBlank(message = "收货人不能为空")
    @Schema(description = "收货人姓名", example = "张三")
    private String name;

    @NotBlank(message = "联系电话不能为空")
    @Schema(description = "联系电话", example = "13800138000")
    private String phone;

    @NotBlank(message = "省不能为空")
    @Schema(description = "省份", example = "广东省")
    private String province;

    @NotBlank(message = "市不能为空")
    @Schema(description = "城市", example = "深圳市")
    private String city;

    @NotBlank(message = "区不能为空")
    @Schema(description = "区县", example = "南山区")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    @Schema(description = "详细地址", example = "科技园路1号")
    private String detail;

    @Schema(description = "是否默认地址 0否 1是", example = "0")
    private Integer isDefault;
}
