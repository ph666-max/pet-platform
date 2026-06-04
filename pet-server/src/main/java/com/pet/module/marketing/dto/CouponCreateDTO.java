package com.pet.module.marketing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "优惠券创建请求参数")
public class CouponCreateDTO implements Serializable {

    @NotNull(message = "优惠券名称不能为空")
    @Schema(description = "优惠券名称", example = "满100减20")
    private String name;

    @NotNull(message = "优惠券类型不能为空")
    @Schema(description = "类型: 1满减 2折扣 3新人券", example = "1")
    private Integer type;

    @NotNull(message = "使用门槛不能为空")
    @DecimalMin(value = "0.00", message = "门槛金额不能为负")
    @Schema(description = "使用门槛金额", example = "100.00")
    private BigDecimal threshold;

    @NotNull(message = "优惠金额不能为空")
    @DecimalMin(value = "0.01", message = "优惠金额必须大于0")
    @Schema(description = "优惠金额/折扣率(折扣券8.5折存85)", example = "20.00")
    private BigDecimal amount;

    @NotNull(message = "生效时间不能为空")
    @Schema(description = "生效开始时间")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "生效结束时间")
    private LocalDateTime endTime;

    @NotNull(message = "发放总量不能为空")
    @Schema(description = "发放总量", example = "1000")
    private Integer total;
}
