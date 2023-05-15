package com.kylin.common.core.filter;

/**
 * 日志处理器
 * @author wuhao
 * @version 1.0 - 2023/4/23
 */
public interface ApiLogHandler {
    /**
     * 日志处理
     * @param apiLog 接口日志对象
     * @return
     * @author wuhao
     * @version 1.0.0 - 2023/4/23
     */
     void handle(ApiLog apiLog);
}
