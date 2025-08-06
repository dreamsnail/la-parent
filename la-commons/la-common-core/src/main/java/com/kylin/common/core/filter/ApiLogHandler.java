package com.kylin.common.core.filter;

/**
 * API日志处理接口
 * @author wuhao
 * @version 1.0 - 2023/4/23
 */
public interface ApiLogHandler {
    
    /**
     * 处理API日志
     * @param apiLog API日志对象
     */
    void handle(ApiLog apiLog);
}
