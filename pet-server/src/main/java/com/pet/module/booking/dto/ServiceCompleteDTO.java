package com.pet.module.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "服务完工请求参数")
public class ServiceCompleteDTO implements Serializable {

    @Size(min = 1, max = 6, message = "完工照数量必须1~6张")
    @Schema(description = "完工照 objectKey 列表", example = "[\"2026/05/photo1.jpg\", \"2026/05/photo2.jpg\"]")
    private List<String> completionPhotos;

    @Schema(description = "完工备注", example = "宠物状态良好，已完成美容")
    private String completionNote;
}
