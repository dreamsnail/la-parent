package com.kylin.common.core.filter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.core.annotation.NoApiInterceptor;
import com.kylin.common.core.annotation.aspect.RsaAspect;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.core.security.SecurityService;
import com.kylin.common.core.util.ServletUtils;
import com.kylin.common.core.util.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * 接口日志过滤器
 * @author wuhao
 * @version 1.0 - 2023/4/23
 */
@Slf4j
//@WebFilter(filterName = "apiLogFilter", urlPatterns = "/**")
//在springsecurity中添加了，所以这个地方就不要注解了
public class ApiLogFilter implements Filter {

    private static String LOCAL_IP;
    
    static {
        try {
            LOCAL_IP = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            LOCAL_IP = "unknown";
            log.warn("获取本机IP失败", e);
        }
    }

    @Override
    public void destroy() {

    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 修复：更灵活的Content-Type检查，支持带charset的情况
        String contentType = request.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            long startTime = System.currentTimeMillis();

            // 检查请求方法上是否存在NoApiInterceptor注解
            HandlerExecutionChain executionChain = getHandlerExecutionChain(httpRequest);
            if (executionChain != null && hasNoApiInterceptorAnnotation(executionChain)) {
                chain.doFilter(request, response);
                return;
            }

            // 包装请求和响应以便获取内容
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(httpRequest);
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(httpResponse);

            try {
                // 处理请求
                chain.doFilter(wrappedRequest, wrappedResponse);
                
                // 记录日志
                recordApiLog(wrappedRequest, wrappedResponse, startTime);
                
            } finally {
                // 重要：将响应内容写回原始响应
                wrappedResponse.copyBodyToResponse();
                // 清理线程本地变量
                ApiLogThreadLocal.remove();
            }
        } else {
            chain.doFilter(request, response);
        }
    }

    private void recordApiLog(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, long startTime) {
        try {
            long endTime = System.currentTimeMillis();
            
            // 获取请求参数
            String requestParams = getRequestParams(request);
            
            // 获取响应内容
            String responseContent = getResponseContent(response);
            
            // 解析响应结果
            ResultBean resultBean = parseResultBean(responseContent);
            
            // 解析响应JSON
            JSONObject resultJson = parseResponseJson(responseContent);
            
            // 获取安全服务
            SecurityService securityService = null;
            try {
                securityService = SpringUtils.getBean(SecurityService.class);
            } catch (Exception e) {
                log.debug("SecurityService未找到或获取失败", e);
            }
            
            // 构建API日志对象
            ApiLog apiLog = ApiLog.builder()
                    .code(resultBean.getCode())
                    .msg(resultBean.getMsg())
                    .times(endTime - startTime)
                    .params(parseJsonSafely(requestParams))
                    .decryptParams(parseJsonSafely(ApiLogThreadLocal.getContext().getDecryptParams()))
                    .result(resultJson)
                    .url(request.getRequestURI())
                    .method(request.getMethod())
                    .exception(ApiLogThreadLocal.getContext().getException())
                    .ip(LOCAL_IP)
                    .userIp(ServletUtils.getIpAddr(request))
                    .userId(securityService != null ? (Long) securityService.getUserId() : null)
                    .build();

            // 处理日志
            handleApiLog(apiLog);
            
        } catch (Exception e) {
            log.error("记录API日志失败", e);
        }
    }
    
    private String getRequestParams(ContentCachingRequestWrapper request) {
        if ("POST".equalsIgnoreCase(request.getMethod()) || "PUT".equalsIgnoreCase(request.getMethod())) {
            // 修复：正确使用ContentCachingRequestWrapper获取请求体
            byte[] content = request.getContentAsByteArray();
            if (content.length > 0) {
                return new String(content, StandardCharsets.UTF_8);
            }
            return "";
        } else {
            // GET等其他方法获取查询参数
            return JSONObject.toJSONString(WebUtils.getParametersStartingWith(request, ""));
        }
    }
    
    private String getResponseContent(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length > 0) {
            return new String(content, StandardCharsets.UTF_8);
        }
        return "";
    }
    
    private ResultBean parseResultBean(String responseContent) {
        try {
            if (!StringUtils.hasText(responseContent)) {
                return new ResultBean(0, "成功，非标准resultbean格式");
            }
            return JSON.parseObject(responseContent, ResultBean.class);
        } catch (Exception e) {
            log.debug("解析ResultBean失败", e);
            return new ResultBean(-2, "解析异常,具体接口返回数据可参考result");
        }
    }
    
    private JSONObject parseResponseJson(String responseContent) {
        try {
            return JSONObject.parseObject(responseContent);
        } catch (Exception e) {
            JSONObject result = new JSONObject();
            result.put("data", responseContent);
            return result;
        }
    }
    
    private JSONObject parseJsonSafely(String jsonString) {
        try {
            return StringUtils.hasText(jsonString) ? JSON.parseObject(jsonString) : null;
        } catch (Exception e) {
            log.debug("解析JSON失败: {}", jsonString, e);
            return null;
        }
    }
    
    private void handleApiLog(ApiLog apiLog) {
        try {
            ApiLogHandler apiLogHandler = SpringUtils.getBean(ApiLogHandler.class);
            if (apiLogHandler != null) {
                apiLogHandler.handle(apiLog);
            } else {
                // 如果没有配置ApiLogHandler，则使用默认的日志输出
                log.info("API调用日志: {} {} - 耗时: {}ms, 状态码: {}, 用户ID: {}", 
                    apiLog.getMethod(), apiLog.getUrl(), apiLog.getTimes(), 
                    apiLog.getCode(), apiLog.getUserId());
            }
        } catch (Exception e) {
            log.error("处理API日志失败", e);
        }
    }

    @Override
    public void init(FilterConfig fConfig) throws ServletException {

    }

    // 辅助方法，用于获取请求的HandlerExecutionChain
    private HandlerExecutionChain getHandlerExecutionChain(HttpServletRequest request) {
        try {
            HandlerMapping handlerMapping = SpringUtils.getBean(RequestMappingHandlerMapping.class);
            if (handlerMapping != null) {
                return handlerMapping.getHandler(request);
            }
        } catch (Exception e) {
            log.debug("获取HandlerExecutionChain失败", e);
        }
        return null;
    }

    // 辅助方法，检查方法上是否存在NoApiInterceptor注解
    private boolean hasNoApiInterceptorAnnotation(HandlerExecutionChain executionChain) {
        Object handler = executionChain.getHandler();
        if (handler instanceof HandlerMethod) {
            Method method = ((HandlerMethod) handler).getMethod();
            return method.isAnnotationPresent(NoApiInterceptor.class);
        }
        return false;
    }
}
