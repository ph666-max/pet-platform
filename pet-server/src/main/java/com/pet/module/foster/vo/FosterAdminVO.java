package com.pet.module.foster.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理后台寄养记录响应")
public class FosterAdminVO extends BaseVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名称")
    private String userName;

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

    @Schema(description = "入住日期")
    private LocalDate checkInDate;

    @Schema(description = "预计退房日期")
    private LocalDate expectedCheckOutDate;

    @Schema(description = "实际退房日期")
    private LocalDate actualCheckOutDate;

    @Schema(description = "日租金")
    private BigDecimal dailyFee;

    @Schema(description = "总费用")
    private BigDecimal totalFee;

    @Schema(description = "状态: 10待入住 20寄养中 30已退房 40待结算 50已完成 99已取消")
    private Integer status;

    @Schema(description = "日志数量")
    private Integer logCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
