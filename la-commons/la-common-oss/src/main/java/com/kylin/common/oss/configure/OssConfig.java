package com.kylin.common.oss.configure;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * OSS 配置
 * @author wuhao
 * @version 1.0 - 2022/8/15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@EnableConfigurationProperties({OssProperties.class})
public class OssConfig {

}
