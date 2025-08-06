package com.kylin.common.log.configure;

import com.kylin.common.log.filter.TraceFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 过滤器配置类
 * 确保TraceFilter能够正确注册
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
@Configuration
public class FilterConfig {

    /**
     * 注册链路追踪过滤器
     * 确保过滤器能够正确拦截所有HTTP请求
     * 
     * @return FilterRegistrationBean
     */
    @Bean
    public FilterRegistrationBean<TraceFilter> traceFilterRegistration() {
        FilterRegistrationBean<TraceFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new TraceFilter());
        registration.addUrlPatterns("/*");
        registration.setName("traceFilter");
        registration.setOrder(1);
        return registration;
    }
} 