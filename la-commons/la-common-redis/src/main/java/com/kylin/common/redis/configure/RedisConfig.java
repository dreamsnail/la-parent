package com.kylin.common.redis.configure;

import com.alibaba.fastjson2.support.spring6.data.redis.GenericFastJsonRedisSerializer;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.cache.annotation.CachingConfigurerSupport;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * redis配置
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
@Configuration
@EnableCaching
@AutoConfigureBefore(RedisAutoConfiguration.class)
public class RedisConfig extends CachingConfigurerSupport
{
    @Bean
    @SuppressWarnings(value = { "unchecked", "rawtypes", "deprecation" })
    public RedisTemplate<Object, Object> redisTemplate(RedisConnectionFactory connectionFactory)
    {
        RedisTemplate<Object, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 4.0：这里之前还精心构造了一个带多态类型信息的 FastJson2JsonRedisSerializer/ObjectMapper，
        // 但从来没有真正赋给 template——实际一直用的是下面这行 GenericFastJsonRedisSerializer，
        // 死代码删掉，保留实际生效的行为不变（这是运行时行为，不是"顺手改成看起来更好的那个"，
        // 存量 Redis 缓存数据是按 GenericFastJsonRedisSerializer 的格式写的，贸然换序列化器
        // 属于行为变更，不属于这次清理的范围）。
        template.setValueSerializer(new GenericFastJsonRedisSerializer());
        // 使用StringRedisSerializer来序列化和反序列化redis的key值
        template.setKeySerializer(new StringRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }
}
