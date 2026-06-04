package com.pet.module.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "创建订单请求参数")
public class OrderCreateDTO implements Serializable {

    @NotNull(message = "地址ID不能为空")
    @Schema(description = "收货地址ID", example = "1")
    private Long addressId;

    @Schema(description = "期望送达日期", example = "2026-05-25")
    private LocalDate deliveryDate;

    @Schema(description = "期望送达时间段", example = "09:00-11:00")
    private String deliveryTimeSlot;

    @Schema(description = "订单备注", example = "请放门口")
    private String remark;

    @Schema(description = "用户优惠券ID")
    private Long userCouponId;

    @Schema(description = "选中的购物车项ID列表（购物车结算模式）")
    private List<Long> cartItemIds;

    @Schema(description = "商品ID（立即购买模式，与cartItemIds互斥）")
    private Long productId;

    @Schema(description = "SKU ID（立即购买模式，可选）")
    private Long skuId;

    @Schema(description = "购买数量（立即购买模式，默认1）")
    private Integer quantity;
}
