package com.pet.common.util;

import io.minio.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class MinioUtil {

    private final MinioClient minioClient;
    private final String internalEndpoint;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.cdn-domain}")
    private String cdnDomain;

    @Value("${minio.public-endpoint:${minio.endpoint}}")
    private String publicEndpoint;

    public MinioUtil(@Value("${minio.endpoint}") String endpoint,
                     @Value("${minio.access-key}") String accessKey,
                     @Value("${minio.secret-key}") String secretKey) {
        this.internalEndpoint = endpoint;
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    @PostConstruct
    public void ensureBucket() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("MinIO bucket 已自动创建: {}", bucketName);
            }
        } catch (Exception e) {
            log.warn("MinIO bucket 初始化检查失败，可能 MinIO 尚未启动: {}", e.getMessage());
        }
    }

    public PresignedUrlVO generatePresignedUrl(String filename, String contentType) {
        String objectKey = generateObjectKey(filename);
        try {
            String uploadUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(bucketName)
                            .object(objectKey)
                            .expiry(10, TimeUnit.MINUTES)
                            .extraQueryParams(Map.of("Content-Type", contentType))
                            .build());
            // 替换为浏览器可访问的公开地址
            if (!publicEndpoint.equals(internalEndpoint)) {
                uploadUrl = uploadUrl.replace(internalEndpoint, publicEndpoint);
            }
            String accessUrl = cdnDomain + "/" + objectKey;
            return new PresignedUrlVO(uploadUrl, objectKey, accessUrl);
        } catch (Exception e) {
            log.error("生成预签名URL失败", e);
            throw new RuntimeException("生成上传地址失败");
        }
    }

    private String generateObjectKey(String filename) {
        String ext = filename.substring(filename.lastIndexOf("."));
        LocalDate now = LocalDate.now();
        return String.format("%d/%02d/%s%s", now.getYear(), now.getMonthValue(), UUID.randomUUID(), ext);
    }

    @Data
    public static class PresignedUrlVO {
        private final String uploadUrl;
        private final String objectKey;
        private final String accessUrl;
    }
}
