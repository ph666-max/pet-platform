package com.pet.module.foster.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "寄养日志详情响应")
public class FosterLogVO extends BaseVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "关联寄养记录ID")
    private Long recordId;

    @Schema(description = "饮食量")
    private String foodAmount;

    @Schema(description = "排便情况")
    private String stoolStatus;

    @Schema(description = "精神状态")
    private String spiritStatus;

    @Schema(description = "备注")
    private String note;

    @Schema(description = "照片URL列表")
    private List<String> photoUrls;

    @Schema(description = "小视频URL")
    private String videoUrl;

    @Schema(description = "日志日期")
    private LocalDate logDate;

    @Schema(description = "宠物名称")
    private String petName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
