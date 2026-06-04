package com.pet.module.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "商品请求参数")
public class ProductDTO implements Serializable {

    @NotNull(message = "分类不能为空")
    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    @Schema(description = "商品名称", example = "皇家猫粮成猫型")
    private String name;

    @Schema(description = "品牌", example = "皇家")
    private String brand;

    @Schema(description = "副标题", example = "适合1岁以上成猫")
    private String subtitle;

    @NotBlank(message = "主图不能为空")
    @Schema(description = "主图URL")
    private String mainImage;

    @Schema(description = "图片列表")
    private List<String> images;

    @Schema(description = "商品详情(HTML)")
    private String detail;

    @NotNull(message = "价格不能为空")
    @Schema(description = "售价", example = "99.00")
    private BigDecimal price;

    @Schema(description = "市场价", example = "129.00")
    private BigDecimal marketPrice;

    @NotNull(message = "库存不能为空")
    @Schema(description = "库存", example = "100")
    private Integer stock;

    @Schema(description = "SKU列表")
    private List<SkuDTO> skus;

    @Data
    @Schema(description = "SKU请求参数")
    public static class SkuDTO implements Serializable {
        @Schema(description = "SKU ID(编辑时传)")
        private Long id;
        @Schema(description = "SKU编码", example = "SKU-001")
        private String skuCode;
        @Schema(description = "规格(JSON)", example = "{\"颜色\":\"白色\",\"尺寸\":\"M\"}")
        private String specs;
        @Schema(description = "价格", example = "99.00")
        private BigDecimal price;
        @Schema(description = "库存", example = "50")
        private Integer stock;
    }
}
