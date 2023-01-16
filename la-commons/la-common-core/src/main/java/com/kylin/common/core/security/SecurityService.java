package com.kylin.common.core.security;

import java.io.Serializable;

/**
 * 安全认证服务接口
 * @author wuhao
 * @version 1.0 - 2022/10/18
 */
public interface SecurityService {

    /**
     * 获取登录用户ID
     * @return
     * @author wuhao
     * @since 2.6.0 - 2022/10/18
     */
    Serializable getUserId();
}
