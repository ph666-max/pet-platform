package com.pet.module.marketing.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "优惠券响应")
public class CouponVO extends BaseVO {

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "类型: 1满减 2折扣 3新人券")
    private Integer type;

    @Schema(description = "使用门槛金额")
    private BigDecimal threshold;

    @Schema(description = "优惠金额/折扣率")
    private BigDecimal amount;

    @Schema(description = "生效开始时间")
    private LocalDateTime startTime;

    @Schema(description = "生效结束时间")
    private LocalDateTime endTime;

    @Schema(description = "发放总量")
    private Integer total;

    @Schema(description = "已领取数")
    private Integer claimed;

    @Schema(description = "已使用数")
    private Integer used;

    @Schema(description = "用户领取状态: 1未使用 2已使用 3已过期（仅mine接口）")
    private Integer status;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "用户优惠券ID（仅mine接口）")
    private Long userCouponId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
