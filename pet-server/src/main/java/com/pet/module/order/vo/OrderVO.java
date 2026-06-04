package com.pet.module.order.vo;

import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "订单响应")
public class OrderVO extends BaseVO {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单类型 1零售 2服务 3寄养")
    private Integer type;

    @Schema(description = "订单状态 10待支付 20待发货 30运输中 40待评价 50已完成 99已取消")
    private Integer status;

    @Schema(description = "订单总额")
    private BigDecimal totalAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "运费")
    private BigDecimal freightAmount;

    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    @Schema(description = "期望送达日期")
    private LocalDate deliveryDate;

    @Schema(description = "期望送达时间段")
    private String deliveryTimeSlot;

    @Schema(description = "收货地址快照JSON")
    private String addressSnapshot;

    @Schema(description = "订单备注")
    private String remark;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "订单明细列表")
    private List<OrderItemVO> items;
}
