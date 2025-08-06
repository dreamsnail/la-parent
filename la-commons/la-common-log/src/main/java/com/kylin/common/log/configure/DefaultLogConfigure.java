package com.kylin.common.log.configure;

import com.kylin.common.log.service.AsyncLogService;
import com.kylin.common.log.service.AsyncLogServiceImpl;
import com.kylin.common.log.service.FeishuBotService;
import com.kylin.common.log.service.FeishuBotServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 日志配置类
 * @author wuhao
 * @since 2.5.0 - 2021/12/10
 */
@Configuration
public class DefaultLogConfigure{

    /**
     * 默认异步日志处理类
     * @return
     * @author wuhao
     * @since 2.2.3 - 2021/12/11
     */
    @Bean
    @ConditionalOnMissingBean
    public AsyncLogService logService()
    {
        return new AsyncLogServiceImpl();
    }

    /**
     * 飞书机器人服务
     * @return
     * @author wuhao
     * @since 2.8.0 - 2024/01/01
     */
    @Bean
    @ConditionalOnMissingBean
    public FeishuBotService feishuBotService()
    {
        return new FeishuBotServiceImpl();
    }

}
