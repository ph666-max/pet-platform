package com.pet.module.payment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "支付响应")
public class PayVO implements Serializable {

    @Schema(description = "支付单号")
    private String payNo;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "支付金额")
    private BigDecimal amount;

    @Schema(description = "支付状态 10待支付 20已支付 30失败 99已取消")
    private Integer status;

    @Schema(description = "支付方式 1模拟 2微信 3支付宝")
    private Integer payType;

    @Schema(description = "第三方交易号")
    private String transactionId;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
