package com.pet.module.store.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "门店新增/编辑请求参数")
public class StoreDTO implements Serializable {

    @NotBlank(message = "门店名称不能为空")
    @Schema(description = "门店名称", example = "宠爱有家·朝阳店")
    private String name;

    @NotBlank(message = "门店地址不能为空")
    @Schema(description = "门店地址", example = "北京市朝阳区xx路xx号")
    private String address;

    @Schema(description = "联系电话", example = "010-12345678")
    private String phone;

    @Schema(description = "经度", example = "116.481028")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "39.989643")
    private BigDecimal latitude;

    @Schema(description = "营业时间", example = "09:00-21:00")
    private String businessHours;

    @Schema(description = "门店Logo图片URL")
    private String logo;

    @Schema(description = "门店简介")
    private String description;

    @Schema(description = "门店公告")
    private String announcement;
}
