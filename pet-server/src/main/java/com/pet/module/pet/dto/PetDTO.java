package com.pet.module.pet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "宠物请求参数")
public class PetDTO implements Serializable {

    @NotBlank(message = "宠物名称不能为空")
    @Size(max = 20, message = "宠物名称最长20位")
    @Schema(description = "宠物名称", example = "豆豆")
    private String name;

    @NotBlank(message = "物种不能为空")
    @Schema(description = "物种", example = "猫")
    private String species;

    @Schema(description = "品种", example = "英短蓝猫")
    private String breed;

    @Schema(description = "性别 0未知 1公 2母", example = "1")
    private Integer gender;

    @Schema(description = "生日", example = "2023-06-15")
    private LocalDate birthday;

    @DecimalMin(value = "0.1", message = "体重最小0.1kg")
    @DecimalMax(value = "100", message = "体重最大100kg")
    @Schema(description = "体重(kg)", example = "4.5")
    private BigDecimal weight;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "疫苗接种历史")
    private List<VaccineItem> vaccineHistory;

    @Schema(description = "过敏史", example = "无")
    private String allergyHistory;

    @Schema(description = "备注", example = "性格温顺")
    private String remark;

    @Data
    @Schema(description = "疫苗接种记录")
    public static class VaccineItem implements Serializable {
        @Schema(description = "疫苗名称", example = "狂犬疫苗")
        private String name;
        @Schema(description = "接种日期", example = "2024-01-15")
        private String date;
        @Schema(description = "接种医院", example = "XX宠物医院")
        private String hospital;
    }
}
