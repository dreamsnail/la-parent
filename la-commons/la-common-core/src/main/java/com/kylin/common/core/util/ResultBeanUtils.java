package com.kylin.common.core.util;

import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.core.exception.ServiceException;

/**
 * 返回对象工具类
 * @author wuhao
 * @version 1.0 - 2025/1/9
 */
public class ResultBeanUtils {

    /**
     * 校验接口返回是否成功
     * @param bean 返回对象
     * @return
     * @author wuhao
     * @version 1.0.0 - 2025/1/9
     */
    public static <T> void validate(ResultBean<T> bean) {
        if(bean == null) {
            throw new ServiceException("服务异常");
        }else if(bean.getCode() != 0) {
            throw new ServiceException(bean.getMsg());
        }
    }
}
