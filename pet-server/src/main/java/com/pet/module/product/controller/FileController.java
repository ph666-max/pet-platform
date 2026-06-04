package com.pet.module.product.controller;

import com.pet.common.exception.BizException;
import com.pet.common.util.MinioUtil;
import com.pet.common.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Tag(name = "文件上传接口")
@RestController
@RequestMapping("/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final MinioUtil minioUtil;

    @Value("${file.local.upload-dir:${user.home}/pet-uploads}")
    private String localUploadDir;

    @Value("${file.local.base-url:http://localhost:8080/uploads}")
    private String localBaseUrl;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "video/mp4", "application/pdf");

    @Operation(summary = "获取预签名上传URL（MinIO可用时）")
    @GetMapping("/presigned-url")
    public Result<MinioUtil.PresignedUrlVO> presignedUrl(
            @RequestParam String filename,
            @RequestParam String contentType) {
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BizException("不支持的文件类型: " + contentType);
        }
        try {
            return Result.ok(minioUtil.generatePresignedUrl(filename, contentType));
        } catch (Exception e) {
            log.warn("MinIO 不可用，预签名URL生成失败: {}", e.getMessage());
            throw new BizException(503, "MinIO 不可用，请使用直传接口");
        }
    }

    @Operation(summary = "直传后端（MinIO不可用时的降级方案）")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BizException("文件不能为空");
        }
        String contentType = file.getContentType();
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BizException("不支持的文件类型: " + contentType);
        }
        if (file.getSize() > 50 * 1024 * 1024) {
            throw new BizException("文件大小不能超过50MB");
        }

        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".bin";
        LocalDate now = LocalDate.now();
        String uuid = UUID.randomUUID().toString();
        String objectKey = String.format("%d/%02d/%s%s", now.getYear(), now.getMonthValue(), uuid, ext);

        File dir = new File(localUploadDir, now.getYear() + "/" + String.format("%02d", now.getMonthValue()));
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException("创建上传目录失败");
        }
        try {
            file.transferTo(new File(dir, uuid + ext));
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BizException("文件保存失败");
        }

        String accessUrl = localBaseUrl + "/" + objectKey;
        return Result.ok(Map.of("objectKey", objectKey, "accessUrl", accessUrl));
    }
}
