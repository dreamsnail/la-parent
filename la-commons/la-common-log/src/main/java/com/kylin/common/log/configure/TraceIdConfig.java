package com.kylin.common.log.configure;

import com.kylin.common.log.util.TraceUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * 链路追踪ID配置类
 * 自动从Spring环境中获取应用名称并设置到TraceUtils中
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
@Configuration
public class TraceIdConfig {
    
    @Value("${spring.application.name:unknown-app}")
    private String applicationName;
    
    /**
     * 初始化时设置应用名称到TraceUtils
     */
    @PostConstruct
    public void initApplicationName() {
        TraceUtils.setApplicationName(applicationName);
    }
} 