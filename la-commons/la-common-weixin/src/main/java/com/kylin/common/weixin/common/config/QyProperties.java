package com.kylin.common.weixin.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 企业微信配置
 * @author wuhao
 * @version 1.0.0 - 2025/5/9
 */
@Data
@ConfigurationProperties(prefix = "la.weixin.qy")
public class QyProperties {

    /** 企业ID */
    private String corpId;
    /** 企业secret */
    private String corpSecret;
    /** 应用ID */
    private String agentId;
}
