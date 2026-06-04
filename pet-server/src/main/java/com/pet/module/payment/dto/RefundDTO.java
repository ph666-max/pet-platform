package com.pet.module.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "退款申请请求参数")
public class RefundDTO implements Serializable {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @NotNull(message = "退款金额不能为空")
    @Schema(description = "退款金额", example = "99.00")
    private BigDecimal amount;

    @Schema(description = "退款原因", example = "不想要了")
    private String reason;
}
