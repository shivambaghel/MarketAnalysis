package com.code.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.servlet.MultipartConfigElement;

@Configuration
public class SysConfig {

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        final long maxFileSize = (long) 1024 * 1024 * 50;
        final long maxRequestSize = maxFileSize * 2; 
        return new MultipartConfigElement("/tmp", maxFileSize, maxRequestSize, 0);
    }
}
