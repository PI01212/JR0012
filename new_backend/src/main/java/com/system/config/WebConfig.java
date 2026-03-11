package com.system.config; // 【关键】务必修改这里，使其成为启动类的子包！

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. 获取项目根目录绝对路径
        String projectRoot = System.getProperty("user.dir");

        // 2. 拼接 uploads 目录
        File uploadDir = new File(projectRoot, "uploads");

        // 3. 转换为 Spring 需要的 file: 协议格式，并统一斜杠
        // 结果示例: file:/D:/code/project/uploads/
        String resourcePath = "file:" + uploadDir.getAbsolutePath().replace("\\", "/") + "/";

        // 【调试打印】重启后控制台必须看到这一行，否则说明类没被加载！
        System.out.println(">>> [WebConfig] 静态资源映射已注册 <<<");
        System.out.println(">>> 访问 URL: http://localhost:9092/uploads/xxx.jpg");
        System.out.println(">>> 本地物理路径: " + resourcePath);
        System.out.println(">>> 目录是否存在: " + uploadDir.exists());

        // 4. 注册映射
        // 拦截所有 /uploads/** 开头的请求
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(resourcePath);
    }
}