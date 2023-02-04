package com.kylin.common.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 登录相关参数配置
 * @author wuhao
 * @version 1.0 - 2023/2/4
 */
@Data
@ConfigurationProperties(prefix = "la.security.login")
public class LoginProperties {

    /** token过期时间，单位:秒 */
    private Long expireTimes;
    /** 刷新token过期时间，单位:秒 */
    private Long refreshTokenTimes;
    /** 是否开启验证码校验 */
    private boolean enableCaptcha;
    /** 登录类型，用来区分前后台用户登录中redis的前缀 */
    private String loginType;
}
