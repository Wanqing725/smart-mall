package com.smartmall.common.service;

import com.smartmall.config.MinioProperties;
import com.smartmall.exception.BusinessException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

/**
 * MinIO 对象存储服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    /**
     * 上传文件
     *
     * @param file 文件
     * @param dir  对象目录（如 avatar/1001）
     * @return 访问 URL
     */
    public String upload(MultipartFile file, String dir) {
        ensureBucket();
        String objectKey = buildObjectKey(file, dir);
        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(objectKey)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        } catch (Exception e) {
            log.error("文件上传失败：{}", objectKey, e);
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }
        return buildUrl(objectKey);
    }

    /**
     * 确保存储桶存在
     */
    private void ensureBucket() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioProperties.getBucket()).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioProperties.getBucket()).build());
                log.info("MinIO 存储桶已创建：{}", minioProperties.getBucket());
            }
        } catch (Exception e) {
            throw new BusinessException("初始化 MinIO 存储桶失败：" + e.getMessage());
        }
    }

    /**
     * 生成对象 Key（含随机文件名）
     */
    private String buildObjectKey(MultipartFile file, String dir) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + extension;
        return dir + "/" + filename;
    }

    /**
     * 生成访问 URL
     */
    private String buildUrl(String objectKey) {
        return minioProperties.getEndpoint() + "/" + minioProperties.getBucket() + "/" + objectKey;
    }
}
