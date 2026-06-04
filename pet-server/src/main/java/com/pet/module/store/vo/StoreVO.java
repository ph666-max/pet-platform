package com.pet.module.store.vo;

import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "门店详情响应")
public class StoreVO extends BaseVO {

    @Schema(description = "门店名称")
    private String name;

    @Schema(description = "门店地址")
    private String address;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "营业时间")
    private String businessHours;

    @Schema(description = "门店Logo图片URL")
    private String logo;

    @Schema(description = "门店简介")
    private String description;

    @Schema(description = "门店公告")
    private String announcement;

    @Schema(description = "状态: 1启用 0停用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
