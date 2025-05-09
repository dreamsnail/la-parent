# la-common-redis 缓存工具包

## 概述

la-common-redis 是一个 Java 快速开发的 Redis 缓存工具包，基于 Spring Data Redis 进行封装，提供简单、易用的 Redis 操作接口。该模块支持各种数据类型的缓存操作，如字符串、列表、集合、哈希等，同时提供了统一的序列化和反序列化处理，实现了 Redis 在项目中的标准化使用。

## 主要功能

### 1. 数据缓存操作

- 支持各种数据类型（String、List、Set、Map）的缓存操作
- 支持设置缓存过期时间
- 提供缓存的存取、删除、判断存在等基本操作
- 支持批量操作和模式匹配查询

### 2. 序列化处理

- 基于 FastJson2 的高性能序列化与反序列化
- 支持复杂对象的缓存和恢复
- 统一的编码解码处理

### 3. Redis Key 规范

- 提供 Redis Key 的抽象接口，实现标准化命名
- 支持模块化的 Key 定义和管理
- 提供默认的过期时间配置

## 核心组件

### 1. 服务类

- **RedisService**：Redis 操作核心服务类，提供丰富的缓存操作方法

### 2. 配置类

- **RedisConfig**：Redis 配置类，配置 RedisTemplate 和序列化方式

### 3. 序列化器

- **FastJson2JsonRedisSerializer**：基于 FastJson2 的 Redis 序列化实现

### 4. Key 管理

- **AbstractRedisKeys**：Redis Key 定义的抽象接口，规范化 Key 的生成和管理

## 使用示例

### 1. 基本字符串缓存操作

```java
import com.kylin.common.redis.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private RedisService redisService;

    /**
     * 缓存用户信息
     */
    public void cacheUserInfo(String userId, UserInfo userInfo) {
        // 存储对象，默认永久保存
        redisService.setCacheObject("user:info:" + userId, userInfo);

        // 存储对象并设置过期时间（秒）
        redisService.setCacheObject("user:info:" + userId, userInfo, 3600);
    }

    /**
     * 获取用户信息
     */
    public UserInfo getUserInfo(String userId) {
        return redisService.getCacheObject("user:info:" + userId);
    }

    /**
     * 删除用户信息缓存
     */
    public void removeUserInfo(String userId) {
        redisService.deleteObject("user:info:" + userId);
    }
}
```

### 2. 列表操作示例

```java
/**
 * 缓存用户消息列表
 */
public void cacheUserMessages(String userId, List<Message> messages) {
    redisService.setCacheList("user:messages:" + userId, messages);
}

/**
 * 获取用户消息列表
 */
public List<Message> getUserMessages(String userId) {
    return redisService.getCacheList("user:messages:" + userId);
}
```

### 3. 哈希操作示例

```java
/**
 * 缓存用户属性
 */
public void cacheUserAttributes(String userId, Map<String, Object> attributes) {
    redisService.setCacheMap("user:attributes:" + userId, attributes);
}

/**
 * 获取用户属性
 */
public Map<String, Object> getUserAttributes(String userId) {
    return redisService.getCacheMap("user:attributes:" + userId);
}

/**
 * 设置单个属性
 */
public void setUserAttribute(String userId, String attrName, Object value) {
    redisService.setCacheMapValue("user:attributes:" + userId, attrName, value);
}

/**
 * 获取单个属性
 */
public Object getUserAttribute(String userId, String attrName) {
    return redisService.getCacheMapValue("user:attributes:" + userId, attrName);
}
```

### 4. 设置过期时间

```java
/**
 * 设置缓存过期时间
 */
public void setExpire(String key, long timeout) {
    // 设置过期时间（秒）
    redisService.expire(key, timeout);
}
```

### 5. 使用自定义 Redis Keys

```java
/**
 * 用户相关的 Redis Keys 定义
 */
public enum UserRedisKeys implements AbstractRedisKeys {

    /** 用户信息 */
    USER_INFO("user:info:"),

    /** 用户消息 */
    USER_MESSAGES("user:messages:"),

    /** 用户会话 */
    USER_SESSION("user:session:", 60 * 30L); // 30分钟过期

    private final String prefix;
    private final Long expireTime;

    UserRedisKeys(String prefix) {
        this(prefix, DEFAULT_EXPIRE_TIME);
    }

    UserRedisKeys(String prefix, Long expireTime) {
        this.prefix = prefix;
        this.expireTime = expireTime;
    }

    @Override
    public String key() {
        return this.prefix;
    }

    @Override
    public String key(String key) {
        return this.prefix + key;
    }

    @Override
    public Long expireTime() {
        return this.expireTime;
    }
}

// 使用示例
public void saveUserInfo(String userId, UserInfo info) {
    String key = UserRedisKeys.USER_INFO.key(userId);
    redisService.setCacheObject(key, info, UserRedisKeys.USER_INFO.expireTime());
}
```

## 配置说明

### 1. 依赖引入

在 pom.xml 中引入依赖：

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-common-redis</artifactId>
</dependency>
```

### 2. Redis 连接配置

在 application.yml 中配置 Redis 连接：

```yaml
spring:
  redis:
    host: 127.0.0.1
    port: 6379
    database: 0
    password: # Redis 服务器密码，默认为空
    timeout: 10000 # 连接超时时间（毫秒）
    lettuce:
      pool:
        max-active: 8 # 连接池最大连接数（使用负值表示没有限制）
        max-wait: -1 # 连接池最大阻塞等待时间（使用负值表示没有限制）
        max-idle: 8 # 连接池中的最大空闲连接
        min-idle: 0 # 连接池中的最小空闲连接
```

### 3. 自定义序列化（可选）

如果需要自定义序列化方式，可以创建配置类：

```java
@Configuration
public class CustomRedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 自定义序列化配置
        // ...

        return template;
    }
}
```

## 常见问题

### 1. 缓存穿透

对于可能导致缓存穿透的场景，建议使用布隆过滤器或者缓存空值的方式解决：

```java
public UserInfo getUserById(String userId) {
    UserInfo userInfo = redisService.getCacheObject("user:" + userId);
    if (userInfo != null) {
        return userInfo;
    }

    // 从数据库查询
    userInfo = userMapper.selectById(userId);

    // 即使为空也缓存，避免缓存穿透
    redisService.setCacheObject("user:" + userId, userInfo != null ? userInfo : new NullUserInfo(), 60);

    return userInfo;
}
```

### 2. 缓存击穿

对于热点数据，建议使用互斥锁或者分布式锁的方式解决：

```java
public UserInfo getUserById(String userId) {
    String lockKey = "lock:user:" + userId;

    UserInfo userInfo = redisService.getCacheObject("user:" + userId);
    if (userInfo != null) {
        return userInfo;
    }

    // 获取互斥锁
    boolean locked = redisService.setCacheObject(lockKey, "1", 10);
    try {
        if (locked) {
            // 从数据库查询
            userInfo = userMapper.selectById(userId);

            // 更新缓存
            redisService.setCacheObject("user:" + userId, userInfo, 3600);

            return userInfo;
        } else {
            // 等待锁释放后重试
            Thread.sleep(50);
            return getUserById(userId);
        }
    } catch (Exception e) {
        throw new RuntimeException(e);
    } finally {
        // 释放锁
        redisService.deleteObject(lockKey);
    }
}
```

### 3. 缓存雪崩

可以通过设置随机过期时间的方式解决：

```java
public void cacheUserInfo(String userId, UserInfo userInfo) {
    // 基础过期时间 + 随机时间
    long randomExpire = 3600 + new Random().nextInt(300);
    redisService.setCacheObject("user:" + userId, userInfo, randomExpire);
}
```

## 注意事项

1. Redis 连接配置需要根据实际环境进行调整，特别是在生产环境中应该正确配置密码和连接池参数
2. 对于大对象的存储，注意序列化后的大小可能会导致性能问题
3. 使用合理的 Key 命名规范，避免 Key 冲突
4. 合理设置过期时间，避免缓存雪崩问题
5. 在分布式环境中使用 Redis 时，需要注意数据一致性问题

## 扩展建议

1. 可以扩展实现更多的缓存场景，如分布式锁、限流等功能
2. 可以增加 Redis 集群支持和哨兵模式配置
3. 可以集成 Redis 消息队列和发布订阅功能
4. 可以添加缓存监控和统计功能
