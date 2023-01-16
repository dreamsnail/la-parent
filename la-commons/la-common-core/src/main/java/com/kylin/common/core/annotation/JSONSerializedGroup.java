package com.kylin.common.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * JSON输出过滤器,多个类组合
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface JSONSerializedGroup {

    JSONSerialized[] value();
}
