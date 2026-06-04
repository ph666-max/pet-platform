package com.pet.module.pet.vo;

import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "宠物信息响应")
public class PetVO extends BaseVO {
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
    @Schema(description = "体重(kg)")
    private BigDecimal weight;
    @Schema(description = "头像URL")
    private String avatar;
    @Schema(description = "疫苗接种历史(JSON)")
    private String vaccineHistory;
    @Schema(description = "过敏史")
    private String allergyHistory;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
