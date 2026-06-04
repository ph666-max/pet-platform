package com.pet.module.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "支付请求参数")
public class PayOrderDTO implements Serializable {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @NotNull(message = "支付方式不能为空")
    @Schema(description = "支付方式: 1模拟 2微信 3支付宝", example = "1")
    private Integer payType;
}
