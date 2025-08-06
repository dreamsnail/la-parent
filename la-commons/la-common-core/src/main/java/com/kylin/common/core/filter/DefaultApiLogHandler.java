package com.kylin.common.core.filter;

import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 默认的API日志处理器实现
 * 当没有其他ApiLogHandler实现时，使用此默认实现
 * @author wuhao
 * @version 1.0 - 2023/4/23
 */
@Slf4j
@Component
@ConditionalOnMissingBean(ApiLogHandler.class)
public class DefaultApiLogHandler implements ApiLogHandler {

    private final Logger logger = LoggerFactory.getLogger("LOG_API");
    
    @Override
    public void handle(ApiLog apiLog) {
        log.info("打印日志了。。。。。");
        logger.info("\n【接口名称】: {} \n【接口路径】：{} \n【接口入参】：{} \n【接口出参】：{} \n【接口耗时】：{} ms",
                apiLog.getUrl(),
                apiLog.getUrl(),
                apiLog.getParams(),
                apiLog.getResult(),
                apiLog.getTimes());
    }
} 