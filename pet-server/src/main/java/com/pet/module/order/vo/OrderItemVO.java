package com.pet.module.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "订单明细响应")
public class OrderItemVO implements Serializable {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "商品ID")
    private Long productId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "SKU ID")
    private Long skuId;

    @Schema(description = "商品名称(快照)")
    private String productName;

    @Schema(description = "商品图片(快照)")
    private String productImage;

    @Schema(description = "SKU规格(快照)")
    private String skuSpecs;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "小计")
    private BigDecimal subtotal;
}
