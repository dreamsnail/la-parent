package com.kylin.common.log.filter;

import com.kylin.common.log.util.TraceUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 链路追踪过滤器
 * 在每个HTTP请求开始时生成或获取链路追踪ID，请求结束时清理
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
@Component
@WebFilter(filterName = "traceFilter", urlPatterns = "/*")
@Order(1)
public class TraceFilter implements Filter {
    
    /**
     * 链路追踪ID的HTTP头名称
     */
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化操作，如果需要的话
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        try {
            // 从请求头中获取链路ID，如果没有则生成新的
            String traceId = httpRequest.getHeader(TRACE_ID_HEADER);
            
            if (traceId != null && !traceId.trim().isEmpty()) {
                // 如果请求头中有链路ID，使用它
                TraceUtils.startTrace(traceId);
            } else {
                // 如果没有，生成新的链路ID
                traceId = TraceUtils.startTrace();
            }
            
            // 将链路ID添加到响应头中，方便调用方获取
            httpResponse.setHeader(TRACE_ID_HEADER, traceId);
            
            // 继续执行后续的过滤器和处理器
            chain.doFilter(request, response);
            
        } finally {
            // 请求结束后清理MDC，避免内存泄漏
            TraceUtils.endTrace();
        }
    }
    
    @Override
    public void destroy() {
        // 销毁操作，如果需要的话
    }
} 