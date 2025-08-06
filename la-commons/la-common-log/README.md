# la-common-log 操作日志工具包

## 概述

la-common-log 是一个 Java 快速开发的操作日志工具包，提供了完整的系统操作日志记录功能。该模块通过 AOP 切面方式，自动记录系统中被标记的接口操作，包括操作人、操作时间、操作内容、操作结果等信息，用于系统审计和问题排查。

**🆕 v2.8.0 新功能：**
- **链路追踪（Trace ID）**：自动为每个请求生成唯一的链路ID，支持分布式系统的调用链追踪
- **飞书告警集成**：自动监控ERROR级别日志并发送飞书群告警，及时发现系统问题

## 主要功能

### 1. 操作日志记录

- 自动记录系统接口的调用情况
- 支持记录操作模块、操作类型、操作人类型等信息
- 记录请求参数和返回结果
- 记录操作 IP 地址
- 支持操作状态的记录（成功/失败）
- **🆕 自动记录链路追踪ID，便于问题追踪**

### 2. 链路追踪（Trace ID）

- 为每个HTTP请求自动生成唯一的链路追踪ID
- 在整个请求处理过程中保持链路ID的一致性
- 支持跨服务调用的链路ID传递（通过X-Trace-Id请求头）
- 在所有日志输出中自动包含链路ID
- 使用MDC（Mapped Diagnostic Context）实现，性能影响极小

### 3. 飞书告警集成

- 自动监控ERROR级别的日志
- 当出现错误时自动发送详细告警到飞书群
- 支持自定义飞书机器人配置
- 异步发送，不影响主业务流程
- 告警信息包含：错误信息、链路ID、类名、方法名、异常堆栈等

### 4. 异步处理

- 基于 Spring 的@Async 注解实现异步日志处理
- 降低日志记录对主业务的性能影响
- 灵活的日志存储扩展机制

### 5. 易用的注解

- 通过@Log 注解简单快速地标记需要记录日志的方法
- 可配置的日志记录内容和行为

## 核心组件

### 1. 注解

- **@Log**：操作日志记录注解，用于标记需要记录日志的方法
  - title：操作模块标题
  - businessType：业务操作类型
  - operatorType：操作人类别
  - isSaveRequestData：是否保存请求参数

### 2. 枚举类

- **BusinessType**：业务操作类型枚举（OTHER、INSERT、UPDATE、DELETE、GRANT 等）
- **OperatorType**：操作人类别枚举（OTHER、MANAGE、MOBILE）
- **BusinessStatus**：操作状态枚举（SUCCESS、FAIL）

### 3. 切面

- **LogAspect**：日志记录切面，拦截带有@Log 注解的方法调用，记录日志信息

### 4. 领域模型

- **OperLog**：操作日志实体，包含完整的日志信息字段（**🆕 包含链路追踪ID**）

### 5. 服务

- **AsyncLogService**：异步日志服务接口，定义了日志保存方法
- **AsyncLogServiceImpl**：异步日志服务默认实现（可被覆盖）
- **🆕 FeishuBotService**：飞书机器人服务接口，提供飞书消息发送功能
- **🆕 FeishuBotServiceImpl**：飞书机器人服务实现

### 6. 工具类

- **LogUtils**：日志工具类，提供获取请求对象和 IP 地址等功能
- **🆕 TraceUtils**：链路追踪工具类，提供链路ID的生成、获取、清理等功能

### 7. 过滤器和Appender

- **🆕 TraceFilter**：链路追踪过滤器，自动为每个请求生成和管理链路ID
- **🆕 FeishuLogAppender**：飞书告警Appender，自动拦截ERROR日志并发送飞书告警

### 8. 配置

- **DefaultLogConfigure**：默认日志配置类，提供默认的日志服务实现

## 快速开始

### 1. 依赖引入

在 pom.xml 中引入依赖：

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-common-log</artifactId>
    <version>2.8.0</version>
</dependency>
```

### 2. 配置飞书机器人

在 `application.yml` 中添加飞书机器人配置：

```yaml
spring:
  application:
    name: your-application-name

feishu:
  bot:
    enabled: true  # 是否启用飞书告警
    webhook: https://open.feishu.cn/open-apis/bot/v2/hook/xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

**获取飞书机器人Webhook地址：**
1. 在飞书群中点击右上角"设置"
2. 选择"群机器人"
3. 点击"添加机器人"
4. 选择"自定义机器人"
5. 配置机器人名称和描述
6. 复制生成的Webhook地址

### 3. 配置Logback

创建或更新 `logback-spring.xml` 配置文件：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- 控制台输出（包含链路ID） -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level [%X{traceId:-}] %logger{50} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- 飞书告警Appender -->
    <appender name="FEISHU" class="com.kylin.common.log.appender.FeishuLogAppender">
        <filter class="ch.qos.logback.classic.filter.LevelFilter">
            <level>ERROR</level>
            <onMatch>ACCEPT</onMatch>
            <onMismatch>DENY</onMismatch>
        </filter>
    </appender>

    <!-- 异步飞书告警 -->
    <appender name="ASYNC_FEISHU" class="ch.qos.logback.classic.AsyncAppender">
        <appender-ref ref="FEISHU"/>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="ASYNC_FEISHU"/>
    </root>
</configuration>
```

### 4. 启用组件扫描

在应用主类上添加包扫描：

```java
@EnableAsync
@SpringBootApplication
@ComponentScan(basePackages = {"com.kylin.common.log", "your.package"})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

## 使用示例

### 1. 基本使用（自动链路追踪）

```java
import com.kylin.common.log.annotation.Log;
import com.kylin.common.log.enums.BusinessType;
import com.kylin.common.log.util.TraceUtils;

@RestController
@RequestMapping("/system/user")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    /**
     * 查询用户列表
     */
    @GetMapping("/list")
    @Log(title = "用户管理", businessType = BusinessType.SELECT)
    public ResultBean<Page<SysUser>> list(SysUser user) {
        // 链路ID会自动记录在日志中
        logger.info("查询用户列表，用户条件: {}", user);
        return ResultBean.onSuccess(userService.selectUserList(user));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    public ResultBean add(@RequestBody SysUser user) {
        try {
            return ResultBean.onSuccess(userService.addUser(user));
        } catch (Exception e) {
            // 这条ERROR日志会自动触发飞书告警
            logger.error("新增用户失败", e);
            throw e;
        }
    }
    
    /**
     * 获取当前链路ID
     */
    @GetMapping("/trace")
    public String getCurrentTrace() {
        String traceId = TraceUtils.getCurrentTraceId();
        return "当前链路ID: " + traceId;
    }
}
```

### 2. 手动发送飞书消息

```java
@Autowired
private FeishuBotService feishuBotService;

public void sendCustomAlert() {
    String traceId = TraceUtils.getCurrentTraceId();
    feishuBotService.sendTextMessage("自定义告警消息\n链路ID: " + traceId);
}
```

### 3. 自定义日志存储实现

```java
import com.kylin.common.log.domain.OperLog;
import com.kylin.common.log.service.AsyncLogService;
import org.springframework.stereotype.Service;

@Service
public class CustomAsyncLogServiceImpl implements AsyncLogService {

    @Autowired
    private SysOperLogMapper operLogMapper;

    @Async
    @Override
    public void saveSysLog(OperLog operLog) {
        // 保存到数据库（现在包含链路ID）
        operLogMapper.insertOperLog(operLog);

        // 或者发送到消息队列
        // kafkaTemplate.send("log-topic", JSON.toJSONString(operLog));
    }
}
```

## 配置说明

### 链路追踪配置

链路追踪功能默认启用，无需额外配置。支持以下HTTP头：

- `X-Trace-Id`: 用于接收上游服务传递的链路ID

### 飞书机器人配置

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `feishu.bot.enabled` | 是否启用飞书告警 | false |
| `feishu.bot.webhook` | 飞书机器人Webhook地址 | 无 |

### 日志格式

日志格式中的 `%X{traceId:-}` 部分会自动显示当前的链路追踪ID：

```
2024-01-01 10:30:15.123 [http-nio-8080-exec-1] INFO  [1704078615123a1b2c3d4] com.example.UserController - 查询用户列表
```

## 业务类型说明

日志模块支持以下业务操作类型：

1. **OTHER**：其它操作
2. **INSERT**：新增操作
3. **UPDATE**：修改操作
4. **DELETE**：删除操作
5. **SELECT**：查询操作
6. **GRANT**：授权操作
7. **EXPORT**：导出操作
8. **IMPORT**：导入操作
9. **FORCE**：强退操作
10. **GENCODE**：生成代码
11. **CLEAN**：清空数据

## 操作人类别

日志模块支持以下操作人类别：

1. **OTHER**：其它
2. **MANAGE**：后台用户
3. **MOBILE**：移动端用户

## 最佳实践

### 1. 链路追踪
- 在微服务调用时，主动传递 `X-Trace-Id` 请求头
- 在关键业务节点记录日志，便于问题追踪
- 避免在循环中频繁获取链路ID

### 2. 飞书告警
- 在生产环境开启飞书告警
- 在开发环境可以关闭以避免噪音
- 重要的业务异常应该记录ERROR级别日志

### 3. 操作日志
- 为重要的业务操作添加@Log注解
- 合理设置businessType以便于日志分类
- 避免在高频调用的方法上使用@Log

## 注意事项

1. **性能影响**: 链路追踪使用ThreadLocal实现，对性能影响很小
2. **内存管理**: 过滤器会在请求结束时自动清理MDC，避免内存泄漏
3. **飞书限流**: 飞书机器人有发送频率限制，避免短时间内大量发送消息
4. **异常处理**: 飞书发送失败不会影响主业务流程
5. 默认的 AsyncLogServiceImpl 只是一个示例实现，实际项目中需要自定义实现 AsyncLogService 接口
6. 根据项目需要，日志可以保存到数据库、日志文件、消息队列等不同位置
7. 异步处理可以减少日志记录对主业务的影响，但需要确保异步线程池配置合理
8. 在记录敏感操作时，注意规避敏感信息（如密码）的记录
9. 对于文件上传等请求，日志记录时要注意避免记录大量二进制数据

## 更新日志

### v2.8.0 (2024-01-01)
- **🆕 新增链路追踪功能**
  - 自动为每个请求生成唯一链路ID
  - 支持跨服务调用的链路ID传递
  - 在所有日志中自动包含链路ID
- **🆕 新增飞书告警集成**
  - 自动监控ERROR级别日志
  - 发送详细告警信息到飞书群
  - 支持自定义机器人配置
- **🆕 优化日志格式**，支持链路ID显示
- **🆕 新增过滤器**自动管理链路ID生命周期
- **🆕 新增工具类**方便链路ID操作
- **🆕 新增自定义Logback Appender**实现飞书告警

## 扩展建议

1. 可以扩展 BusinessType 枚举，增加更多业务操作类型
2. 可以通过实现 AsyncLogService 接口，支持日志的多种存储方式
3. 可以扩展 FeishuBotService 接口，支持更多飞书消息类型（富文本、卡片等）
4. 可以集成其他告警平台（钉钉、企业微信、邮件等）
5. 可以添加链路追踪的采样策略，减少高并发场景下的性能影响

## 联系我们

如有问题或建议，请联系开发团队。
