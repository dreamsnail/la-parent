package com.kylin.common.core.annotation;

import java.lang.annotation.*;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;

/**
 * 接口加密注解
 *
 * @author wuhao
 * @version 1.0 - 2020/4/15
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Rsa {

    /**
     * 参数名称,暂时未实现
     */
    String paramsName() default "reqParams";

}
