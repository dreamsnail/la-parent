package com.kylin.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

/**
 * API日志配置属性
 * @author wuhao
 * @version 1.0 - 2023/4/23
 */
@Data
@ConfigurationProperties(prefix = "api.log")
public class ApiLogProperties {
    
    /**
     * 是否启用API日志
     */
    private boolean enabled = true;
    
    /**
     * 拦截的URL模式
     */
    private List<String> urlPatterns = Arrays.asList("/*");
    
    /**
     * 排除的URL模式
     */
    private List<String> excludePatterns = Arrays.asList(
        "/actuator/**",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/favicon.ico",
        "/static/**",
        "/webjars/**"
    );
    
    /**
     * 是否记录请求参数
     */
    private boolean logParams = true;
    
    /**
     * 是否记录响应结果
     */
    private boolean logResult = true;
    
    /**
     * 慢接口阈值（毫秒）
     */
    private long slowApiThreshold = 3000;
} 