package com.kylin.common.core.util;

/**
 * 核心包工具类
 * @author wuhao
 * @version 1.0 - 2025/8/14
 */
public class CoreUtils {

    /**
     * 将object转为Long对象
     * @author wuhao
     * @version 1.0 - 2025/8/14
     */
    public static Long convertToLong(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Long) {
            return (Long) obj;
        }
        if (obj instanceof String) {
            return Long.parseLong((String) obj);
        }
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        throw new IllegalArgumentException("无法将" + obj.getClass() + "类型转换为Long");
    }
}
