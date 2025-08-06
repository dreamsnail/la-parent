package com.kylin.common.weixin.qy.domain.accesstoken;

import lombok.Data;

/**
 * AccessToken对象
 * 
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
@Data
public class AccessToken {
    /** accessToken 凭证 */
    private String access_token;
    /** 凭证有效时间，单位：秒 */
    private int expires_in;
}
