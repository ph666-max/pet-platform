package com.pet.module.booking.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "预约详情响应")
public class BookingVO extends BaseVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "关联订单ID")
    private Long orderId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "用户ID")
    private Long userId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "门店ID")
    private Long storeId;

    @Schema(description = "门店名称")
    private String storeName;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "宠物ID")
    private Long petId;

    @Schema(description = "宠物名称")
    private String petName;

    @Schema(description = "服务类型")
    private String serviceType;

    @Schema(description = "预约日期")
    private LocalDate bookingDate;

    @Schema(description = "时段开始")
    private String timeStart;

    @Schema(description = "时段结束")
    private String timeEnd;

    @Schema(description = "状态: 10待支付 20待到店 30服务中 40待评价 50已完成 99已取消")
    private Integer status;

    @Schema(description = "核销时间")
    private LocalDateTime checkinTime;

    @Schema(description = "完工时间")
    private LocalDateTime completeTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
