package com.kylin.common.redis.configure;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Redisson配置
 * 
 * @author wuhao
 */
@Configuration
public class RedissonConfig {

    @Value("${spring.redis.host:127.0.0.1}")
    private String host;

    @Value("${spring.redis.port:6379}")
    private int port;

    @Value("${spring.redis.password:}")
    private String password;

    @Value("${spring.redis.database:0}")
    private int database;

    @Value("${spring.redis.timeout:3000}")
    private int timeout;

    /**
     * 配置RedissonClient
     * 自动读取Spring Redis配置，无需重复配置
     */
    @Bean
    @ConditionalOnMissingBean(RedissonClient.class)
    public RedissonClient redissonClient() {
        Config config = new Config();
        
        String address = String.format("redis://%s:%d", host, port);
        
        config.useSingleServer()
              .setAddress(address)
              .setDatabase(database)
              .setTimeout(timeout)
              .setConnectionMinimumIdleSize(10)
              .setConnectionPoolSize(64)
              .setIdleConnectionTimeout(10000)
              .setConnectTimeout(10000)
              .setRetryAttempts(3)
              .setRetryInterval(1500);
        
        // 如果密码不为空则设置密码
        if (StringUtils.hasText(password)) {
            config.useSingleServer().setPassword(password);
        }
        
        return Redisson.create(config);
    }
}