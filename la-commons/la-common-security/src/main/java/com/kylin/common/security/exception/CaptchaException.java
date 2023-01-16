package com.kylin.common.security.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * 验证码异常
 * @author wuhao
 * @version 1.0 - 2023/1/12
 */
public class CaptchaException extends AuthenticationException {
    public CaptchaException(String msg) {
        super(msg);
    }
}
