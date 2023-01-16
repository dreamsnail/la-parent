package com.kylin.common.security.service.handler;

import com.kylin.common.security.domain.LoginUser;

import javax.servlet.http.HttpServletRequest;

/**
 * 登录处理
 * @author wuhao
 * @version 1.0 - 2022/10/10
 */
public interface LoginHandle {

    /**
     * 登录处理
     * @param request request请求
     * @return
     * @author wuhao
     * @since 2.6.0 - 2022/10/10
     */
     LoginUser handle(HttpServletRequest request);

    /**
     * 是否支持该授权模式处理
     * @param grantType 授权模式
     * @return
     * @author wuhao
     * @since 2.6.0 - 2022/10/10
     */
     boolean supports(String grantType);
}
