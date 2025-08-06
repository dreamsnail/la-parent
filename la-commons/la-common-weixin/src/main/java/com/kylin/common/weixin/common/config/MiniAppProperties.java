package com.kylin.common.weixin.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 小程序配置
 * 
 * @author wuhao
 * @version 1.0.0 - 2025/5/12
 */
@Data
@ConfigurationProperties(prefix = "la.weixin.miniapp")
public class MiniAppProperties {

    /** 小程序ID */
    private String appId;
    /** 小程序secret */
    private String appSecret;
}
