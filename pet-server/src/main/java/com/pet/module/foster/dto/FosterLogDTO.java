package com.pet.module.foster.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "寄养日志录入请求参数")
public class FosterLogDTO implements Serializable {

    @Schema(description = "饮食量(如:正常/偏少/偏多)", example = "正常")
    private String foodAmount;

    @Schema(description = "排便情况(如:正常/偏软/腹泻)", example = "正常")
    private String stoolStatus;

    @Schema(description = "精神状态(如:活泼/一般/萎靡)", example = "活泼")
    private String spiritStatus;

    @Schema(description = "备注", example = "今天食欲不错")
    private String note;

    @Size(max = 6, message = "照片最多上传6张")
    @Schema(description = "照片URL列表(最多6张)")
    private List<String> photoUrls;

    @Schema(description = "小视频URL")
    private String videoUrl;
}
