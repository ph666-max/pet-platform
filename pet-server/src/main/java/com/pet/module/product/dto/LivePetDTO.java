package com.pet.module.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "活体宠物请求参数")
public class LivePetDTO implements Serializable {

    @Schema(description = "关联商品ID(编辑时传)")
    private Long productId;

    @NotNull(message = "门店不能为空")
    @Schema(description = "所属门店ID", example = "1")
    private Long storeId;

    @NotBlank(message = "宠物名称不能为空")
    @Schema(description = "宠物名称", example = "小花")
    private String name;

    @NotBlank(message = "物种不能为空")
    @Schema(description = "物种", example = "猫")
    private String species;

    @Schema(description = "品种", example = "布偶猫")
    private String breed;

    @Schema(description = "性别 0未知 1公 2母", example = "2")
    private Integer gender;

    @Schema(description = "生日", example = "2024-03-10")
    private LocalDate birthday;

    @Schema(description = "芯片号(一宠一码)", example = "CHIP-2024-001")
    private String chipNo;

    @Schema(description = "血统证书URL")
    private String bloodlineCert;

    @Schema(description = "健康状态", example = "健康")
    private String healthStatus;

    @Schema(description = "疫苗接种历史")
    private List<VaccineItem> vaccineHistory;

    @Schema(description = "品相视频URL")
    private String videoUrl;

    @Data
    @Schema(description = "疫苗接种记录")
    public static class VaccineItem implements Serializable {
        @Schema(description = "疫苗名称", example = "猫三联")
        private String name;
        @Schema(description = "接种日期", example = "2024-06-15")
        private String date;
        @Schema(description = "接种医院", example = "XX宠物医院")
        private String hospital;
    }
}
