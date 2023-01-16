package com.kylin.common.core.beans;

/**
 * 错误码接口
 * 新的业务码接口均需要实现该接口
 *
 * @author wuhao
 * @since  2.0.0 - 2021-04-29
 */
public interface ResultCode {

    /**
     * 获取错误码
     * @return  错误码
     */
    int getCode();

    /**
     * 获取错误信息
     * @return 错误信息
     */
    String getMsg();
}
