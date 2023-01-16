package com.kylin.common.kafka.logback;

import ch.qos.logback.classic.spi.ILoggingEvent;

/**
 * 定义格式化接口
 * @author wuhao
 * @version 1.0 - 2021/10/25
 */
public interface Formatter {
    String format(ILoggingEvent event);
}
