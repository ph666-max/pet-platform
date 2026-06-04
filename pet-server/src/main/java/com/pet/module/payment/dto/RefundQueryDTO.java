package com.pet.module.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "退款查询请求参数")
public class RefundQueryDTO implements Serializable {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "退款状态: 10待审核 20已通过 30已拒绝 40退款成功")
    private Integer status;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "页码", example = "1")
    private Integer page = 1;

    @Schema(description = "每页数量", example = "20")
    private Integer size = 20;
}
