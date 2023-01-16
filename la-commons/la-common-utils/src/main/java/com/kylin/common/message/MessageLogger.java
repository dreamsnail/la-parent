package com.kylin.common.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 信息服务日志
 *
 * @author wuhao
 * @version 1.0 - 2020/3/24
 */
public class MessageLogger {

    private final static Logger logger = LoggerFactory.getLogger("MESSAGE");

    public static void debug(String message){
        logger.debug(message);
    }

    public static void info(String message) {
        logger.info(message);
    }

    public static void error(String message){
        logger.error(message);
    }
}
