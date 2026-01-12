package com.cg.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ClassNome: CorsConfig
 * Description:
 *
 * @Author zeng
 * @Create 2025/11/29 29
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 允许所有路径
                .allowedOrigins("http://localhost:3000")  // 允许的前端地址
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 允许的请求方法
                .allowedHeaders("*")  // 允许所有请求头
                .allowCredentials(true)  // 允许携带凭证（如 cookies）
                .maxAge(3600);  // 预检请求的缓存时间
    }

    /**
     * 配置静态资源映射
     * 将 /img/** 映射到配置的上传路径，使图片可以在网页上展示
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保路径以 / 结尾，并且使用 file: 协议访问外部文件系统
        String path = uploadPath.endsWith("/") ? uploadPath : uploadPath + "/";
        // Windows 路径需要转换为 URL 格式（使用 / 而不是 \）
        path = path.replace("\\", "/");
        
        registry.addResourceHandler("/img/**")
                .addResourceLocations("file:" + path);
    }
}
