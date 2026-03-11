package com.system.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class FileUploadUtil {

    // 从配置文件读取基础上传路径，例如：D:/uploads/pet-system
    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    /**
     * 单文件上传
     * @param file 上传的文件
     * @param subDir 子目录 (如 "pet", "avatar")
     * @return 相对访问路径 (如 "/uploads/pet/2026/02/uuid.jpg")
     */
    public String uploadFile(MultipartFile file, String subDir) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 生成日期文件夹结构：/subDir/yyyy/MM
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String fullPath = uploadPath + "/" + subDir + "/" + datePath;

        // 创建目录
        File dir = new File(fullPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

        // 保存文件
        Path filePath = Paths.get(fullPath, fileName);
        Files.copy(file.getInputStream(), filePath);

        log.info("文件上传成功: {}", filePath.toString());

        // 返回相对路径，供前端拼接域名访问
        // 假设配置了静态资源映射 /uploads/** -> file:./uploads/
        return "/uploads/" + subDir + "/" + datePath + "/" + fileName;
    }

    /**
     * 多文件上传
     */
    public List<String> uploadFiles(List<MultipartFile> files, String subDir) throws IOException {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                urls.add(uploadFile(file, subDir));
            }
        }
        return urls;
    }

    /**
     * 删除文件
     */
    public boolean deleteFile(String relativePath) {
        try {
            // 去掉开头的 /uploads 以便拼接本地绝对路径，或者直接拼接
            // 这里假设 relativePath 就是 /uploads/...
            String fullPath = uploadPath + relativePath.replace("/uploads", "");
            File file = new File(fullPath);
            if (file.exists()) {
                return file.delete();
            }
        } catch (Exception e) {
            log.error("删除文件失败: {}", relativePath, e);
        }
        return false;
    }
}