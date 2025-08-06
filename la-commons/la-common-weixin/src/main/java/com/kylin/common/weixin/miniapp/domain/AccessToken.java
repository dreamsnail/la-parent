package com.kylin.common.weixin.miniapp.domain;

import com.kylin.common.weixin.miniapp.domain.common.ResponseEntity;
import lombok.Data;

/**
 * 小程序accessToken
 * @author wuhao
 * @version 1.0 - 2025/5/12
 */
@Data
public class AccessToken {

    private String accessToken;
    private Long expiresIn;
}
