package com.pet.module.review.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "评价详情响应")
public class ReviewVO extends BaseVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "订单ID")
    private Long orderId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名称")
    private String userName;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "评分(1-5星)")
    private Integer star;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "照片URL列表")
    private List<String> photoUrls;

    @Schema(description = "状态: 1待审核 2已通过 3已拒绝")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
