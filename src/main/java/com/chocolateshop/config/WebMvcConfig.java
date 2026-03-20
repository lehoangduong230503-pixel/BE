package com.chocolateshop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve ảnh upload từ thư mục uploads/ — dùng absolute path từ working directory
        String uploadPath = System.getProperty("user.dir") + "/uploads/";
        // Normalize path separator cho Windows
        uploadPath = uploadPath.replace("\\", "/").replace("\\", "/");
        if (!uploadPath.startsWith("/")) {
            uploadPath = "/" + uploadPath;
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
    }
}