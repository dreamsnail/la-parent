package com.kylin.common.security.annotation;

import java.lang.annotation.*;

/**
 * 无需登录注解
 * @author wuhao
 * @since 2.2.4 - 2022/8/22
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoLogin
{
    /** 不需要登录的地址 */
    String[] value();
}
