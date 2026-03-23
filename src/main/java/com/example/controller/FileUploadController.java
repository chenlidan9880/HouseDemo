package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.service.OssService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * 文件上传控制器（房东房源图片）
 */
@RestController
@RequestMapping("/api/host/upload")
@CrossOrigin(origins = "*")
public class FileUploadController {

    @Autowired
    private OssService ossService;

    /**
     * 上传多张房源图片到 OSS
     * 请求示例：FormData 中 key 为 files，value 为多个图片文件
     */
    @PostMapping("/images")
    public ResponseEntity<ApiResponse<List<String>>> uploadImages(@RequestParam("files") MultipartFile[] files) {
        List<MultipartFile> fileList = Arrays.asList(files);
        List<String> urls = ossService.uploadFiles(fileList);
        return ResponseEntity.ok(ApiResponse.success("上传图片成功", urls));
    }
}

