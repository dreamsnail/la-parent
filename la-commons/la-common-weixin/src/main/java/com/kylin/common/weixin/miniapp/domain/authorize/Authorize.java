package com.kylin.common.weixin.miniapp.domain.authorize;

import lombok.Data;

/**
 * 授权信息对象
 * @author wuhao
 * @version 1.0 - 2025/5/12
 */
@Data
public class Authorize {
    private String openid;
    private String sessionKey;
    private String unionid;
}
