package com.pet.module.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "评价提交请求参数")
public class ReviewSubmitDTO implements Serializable {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低1星")
    @Max(value = 5, message = "评分最高5星")
    @Schema(description = "评分(1-5星)", example = "5")
    private Integer star;

    @Schema(description = "评价内容", example = "服务很好，非常满意")
    private String content;

    @Size(max = 9, message = "照片最多上传9张")
    @Schema(description = "照片URL列表(最多9张)")
    private List<String> photoUrls;
}
