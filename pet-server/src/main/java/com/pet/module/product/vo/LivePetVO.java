package com.pet.module.product.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "活体宠物响应")
public class LivePetVO extends BaseVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "关联商品ID")
    private Long productId;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "所属门店ID")
    private Long storeId;
    @Schema(description = "宠物名称")
    private String name;
    @Schema(description = "物种")
    private String species;
    @Schema(description = "品种")
    private String breed;
    @Schema(description = "性别 0未知 1公 2母")
    private Integer gender;
    @Schema(description = "生日")
    private LocalDate birthday;
    @Schema(description = "芯片号")
    private String chipNo;
    @Schema(description = "血统证书URL")
    private String bloodlineCert;
    @Schema(description = "健康状态")
    private String healthStatus;
    @Schema(description = "疫苗接种历史(JSON)")
    private String vaccineHistory;
    @Schema(description = "品相视频URL")
    private String videoUrl;
    @Schema(description = "状态 0下架 1上架")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
