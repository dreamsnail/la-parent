package com.kylin.common.core.filter;

import lombok.Data;

/**
 * 日志扩展对象
 * @author wuhao
 * @version 1.0.0 - 2023/4/23
 */
@Data
public class ApiLogExtend {
    private String decryptParams;
    private String exception;
}
