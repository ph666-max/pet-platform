package com.pet.module.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "购物车结算预计算响应")
public class CartCheckoutVO implements Serializable {

    @Schema(description = "选中商品明细")
    private List<CartItemVO> items;

    @Schema(description = "商品总额")
    private BigDecimal totalAmount;

    @Schema(description = "运费")
    private BigDecimal freightAmount;

    @Schema(description = "应付总金额")
    private BigDecimal payAmount;
}
