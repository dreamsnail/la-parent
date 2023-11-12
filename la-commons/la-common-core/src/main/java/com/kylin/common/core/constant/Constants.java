package com.kylin.common.core.constant;

/**
 * 通用常量信息
 * 
 * @author wuhao
 */
public class Constants
{
    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * UTF-8 字符集
     */
    public static final String UTF8 = "UTF-8";

    /**
     * GBK 字符集
     */
    public static final String GBK = "GBK";

    /**
     * http请求
     */
    public static final String HTTP = "http://";

    /**
     * https请求
     */
    public static final String HTTPS = "https://";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";
    public static final String SYS_CONFIG_GROUP_KEY = "sys_config:group:";

    /**
     * 客户端应用管理 cache key
     */
    public static final String SYS_CLIENT_KEY = "sys_client:";

}
