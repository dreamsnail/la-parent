package com.kylin.common.datascope.service;

import com.baomidou.mybatisplus.extension.api.R;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.lang.ObjectUtils;
import com.kylin.common.security.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kylin.system.api.RemoteUserService;
import com.kylin.system.api.model.UserInfo;

/**
 * 同步调用用户服务
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
@Service
public class AwaitUserService
{
    private static final Logger log = LoggerFactory.getLogger(AwaitUserService.class);

    @Autowired
    private RemoteUserService remoteUserService;

    /**
     * 查询当前用户信息
     * 
     * @return 用户基本信息
     */
    public UserInfo info()
    {
        String username = SecurityUtils.getUsername();
        ResultBean<UserInfo> userResult = remoteUserService.getUserInfo(username);
        if (ObjectUtils.isEmpty(userResult) || ObjectUtils.isEmpty(userResult.getData()))
        {
            log.info("数据权限范围查询用户：{} 不存在.", username);
            return null;
        }
        return userResult.getData();
    }
}
