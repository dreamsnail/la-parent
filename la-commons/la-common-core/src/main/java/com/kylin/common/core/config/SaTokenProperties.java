package com.kylin.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 拦截器扩展配置
 */
@Data
@ConfigurationProperties(prefix = "sa-token.interceptor")
public class SaTokenProperties {

    /**
     * 额外排除登录校验的路径，叠加到默认排除路径之上
     * 默认排除路径：/, /code, /auth/login, /oss/**, /error, /favicon.ico, /user/**
     */
    private List<String> excludePathPatterns = new ArrayList<>();
}
