package com.example.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.example.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 阿里云 OSS 文件上传服务
 */
@Service
public class OssService {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    /**
     * 可选前缀目录，例如 houses/
     */
    @Value("${aliyun.oss.dir:}")
    private String dir;

    private String normalizeEndpoint(String endpoint) {
        if (endpoint == null || endpoint.trim().isEmpty()) {
            throw new BusinessException("OSS endpoint 未配置");
        }
        String e = endpoint.trim();
        if (e.startsWith("http://") || e.startsWith("https://")) {
            return e;
        }
        return "https://" + e;
    }

    private String endpointHost(String endpoint) {
        String e = normalizeEndpoint(endpoint);
        if (e.startsWith("https://")) {
            return e.substring("https://".length());
        }
        if (e.startsWith("http://")) {
            return e.substring("http://".length());
        }
        return e;
    }

    /**
     * 上传多张图片到 OSS，返回图片访问 URL 列表
     */
    public List<String> uploadFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String normalizedEndpoint = normalizeEndpoint(endpoint);
        OSS ossClient = new OSSClientBuilder().build(normalizedEndpoint, accessKeyId, accessKeySecret);
        try {
            List<String> urls = new ArrayList<>();
            String datePath = LocalDate.now().toString(); // 例如：2026-02-24
            String host = endpointHost(endpoint);

            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) {
                    continue;
                }
                String original = file.getOriginalFilename();
                String ext = "";
                if (original != null && original.contains(".")) {
                    ext = original.substring(original.lastIndexOf("."));
                }
                String objectName = (dir == null ? "" : dir)
                        + datePath + "/"
                        + UUID.randomUUID().toString().replace("-", "")
                        + ext;

                try {
                    ossClient.putObject(bucketName, objectName, file.getInputStream());
                } catch (IOException e) {
                    throw new BusinessException("上传文件失败：" + e.getMessage());
                }

                String url = "https://" + bucketName + "." + host + "/" + objectName;
                urls.add(url);
            }

            if (urls.isEmpty()) {
                throw new BusinessException("没有有效的图片文件被上传");
            }
            return urls;
        } finally {
            ossClient.shutdown();
        }
    }
}

