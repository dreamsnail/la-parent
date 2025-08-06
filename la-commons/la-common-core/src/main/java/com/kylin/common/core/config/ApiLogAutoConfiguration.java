package com.kylin.common.core.config;

import com.kylin.common.core.filter.ApiLogFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * API日志自动配置
 * @author wuhao
 * @version 1.0 - 2023/4/23
 */
@Configuration
@EnableConfigurationProperties(ApiLogProperties.class)
@ConditionalOnProperty(prefix = "api.log", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ApiLogAutoConfiguration {
    
    @Bean
    public FilterRegistrationBean<ApiLogFilter> apiLogFilterRegistration(ApiLogProperties properties) {
        FilterRegistrationBean<ApiLogFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new ApiLogFilter());
        registration.addUrlPatterns(properties.getUrlPatterns().toArray(new String[0]));
        registration.setName("apiLogFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
} 