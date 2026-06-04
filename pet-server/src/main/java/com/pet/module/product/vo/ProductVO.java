package com.pet.module.product.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商品响应")
public class ProductVO extends BaseVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "分类ID")
    private Long categoryId;
    @Schema(description = "分类名称")
    private String categoryName;
    @Schema(description = "商品名称")
    private String name;
    @Schema(description = "品牌")
    private String brand;
    @Schema(description = "副标题")
    private String subtitle;
    @Schema(description = "主图URL")
    private String mainImage;
    @Schema(description = "图片列表(JSON)")
    private String images;
    @Schema(description = "详情(HTML)")
    private String detail;
    @Schema(description = "售价")
    private BigDecimal price;
    @Schema(description = "市场价")
    private BigDecimal marketPrice;
    @Schema(description = "库存")
    private Integer stock;
    @Schema(description = "销量")
    private Integer sales;
    @Schema(description = "状态 0下架 1上架")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "SKU列表")
    private List<SkuVO> skus;

    @Data
    @EqualsAndHashCode(callSuper = true)
    @Schema(description = "SKU响应")
    public static class SkuVO extends BaseVO {
        @Schema(description = "SKU编码")
        private String skuCode;
        @Schema(description = "规格(JSON)")
        private String specs;
        @Schema(description = "价格")
        private BigDecimal price;
        @Schema(description = "库存")
        private Integer stock;
    }
}
