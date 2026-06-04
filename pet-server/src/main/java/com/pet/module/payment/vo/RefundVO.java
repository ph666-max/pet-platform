package com.pet.module.payment.vo;

import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "退款响应")
public class RefundVO extends BaseVO {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "退款金额")
    private BigDecimal amount;

    @Schema(description = "退款原因")
    private String reason;

    @Schema(description = "退款状态 10待审核 20已通过 30已拒绝 40退款成功")
    private Integer status;

    @Schema(description = "第三方退款交易号")
    private String transactionId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
