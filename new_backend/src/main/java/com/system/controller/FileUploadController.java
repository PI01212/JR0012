package com.system.controller;

import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.utils.FileUploadUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/common/file")
public class FileUploadController {

    @Autowired
    private FileUploadUtil fileUploadUtil;

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    // 假设你的服务地址，实际项目中建议从配置读取
    @Value("${server.url:http://localhost:9092}")
    private String serverUrl;

    /**
     * 单文件上传 (通用接口)
     */
    @PostMapping("/upload")
    public ResponseResult uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "上传文件不能为空");
        }
        try {
            // 上传到 "pets" 目录
            String relativePath = fileUploadUtil.uploadFile(file, "lost");
            String fullUrl = serverUrl + relativePath;

            log.info("文件上传成功：{}", fullUrl);
            return ResponseResult.okResult(fullUrl);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "上传失败：" + e.getMessage());
        }
    }

    /**
     * 多文件上传 (可选，如果前端喜欢一次传多个)
     */
    @PostMapping("/uploadBatch")
    public ResponseResult uploadFiles(@RequestParam("files") List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "文件列表为空");
        }
        try {
            List<String> urls = new ArrayList<>();
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String relativePath = fileUploadUtil.uploadFile(file, "pets");
                    urls.add(serverUrl + relativePath);
                }
            }
            return ResponseResult.okResult(urls);
        } catch (IOException e) {
            log.error("批量上传失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "上传失败：" + e.getMessage());
        }
    }
}