package com.kylin.common.message.configure;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/**
 * @author wuhao
 * @version 1.0 - 2025/1/7
 */

//@Configuration
//@ConditionalOnClass(JavaMailSender.class)
public class MailAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        // 设置默认值或者读取配置文件中的属性
        return mailSender;
    }
}
