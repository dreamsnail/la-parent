package com.kylin.common.weixin.common.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 微信配置
 * @author wuhao
 * @version 1.0 - 2022/8/15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@EnableConfigurationProperties({QyProperties.class, MiniAppProperties.class, PayProperties.class})
public class WechatConfig {

}
