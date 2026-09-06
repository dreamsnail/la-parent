package com.kylin.common.message.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云短信配置属性
 * 4.0：前缀统一改成 la.*
 */
@Data
@ConfigurationProperties(prefix = "la.sms.aliyun")
public class AliyunSmsProperties {

    /** AccessKey ID */
    private String accessKeyId;

    /** AccessKey Secret */
    private String accessKeySecret;

    /** 短信签名 */
    private String signName;

    /** 短信模板CODE */
    private String templateCode;

    /** 地域节点，默认为 cn-hangzhou */
    private String endpoint = "dysmsapi.aliyuncs.com";
}
