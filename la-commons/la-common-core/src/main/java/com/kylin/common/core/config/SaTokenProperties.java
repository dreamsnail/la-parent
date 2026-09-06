package com.kylin.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 拦截器扩展配置
 * 4.0：前缀统一改成 la.*——这是框架自己的扩展配置类，不是 sa-token-spring-boot3-starter
 * 官方的属性类，继续用 sa-token.* 前缀会和官方保留命名空间冲突（比如官方以后加了个
 * sa-token.interceptor.* 配置，会跟这里打架）。
 */
@Data
@ConfigurationProperties(prefix = "la.security.interceptor")
public class SaTokenProperties {

    /**
     * 额外排除登录校验的路径，叠加到默认排除路径之上
     * 默认排除路径：/, /code, /auth/login, /oss/**, /error, /favicon.ico
     */
    private List<String> excludePathPatterns = new ArrayList<>();
}
