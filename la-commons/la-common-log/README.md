# la-common-log 操作日志工具包

## 概述

la-common-log 是一个 Java 快速开发的操作日志工具包，提供了完整的系统操作日志记录功能。该模块通过 AOP 切面方式，自动记录系统中被标记的接口操作，包括操作人、操作时间、操作内容、操作结果等信息，用于系统审计和问题排查。

## 主要功能

### 1. 操作日志记录

- 自动记录系统接口的调用情况
- 支持记录操作模块、操作类型、操作人类型等信息
- 记录请求参数和返回结果
- 记录操作 IP 地址
- 支持操作状态的记录（成功/失败）

### 2. 异步处理

- 基于 Spring 的@Async 注解实现异步日志处理
- 降低日志记录对主业务的性能影响
- 灵活的日志存储扩展机制

### 3. 易用的注解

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

- **OperLog**：操作日志实体，包含完整的日志信息字段

### 5. 服务

- **AsyncLogService**：异步日志服务接口，定义了日志保存方法
- **AsyncLogServiceImpl**：异步日志服务默认实现（可被覆盖）

### 6. 工具类

- **LogUtils**：日志工具类，提供获取请求对象和 IP 地址等功能

### 7. 配置

- **DefaultLogConfigure**：默认日志配置类，提供默认的日志服务实现

## 使用示例

### 1. 在 Controller 方法上添加@Log 注解

```java
import com.kylin.common.log.annotation.Log;
import com.kylin.common.log.enums.BusinessType;

@RestController
@RequestMapping("/system/user")
public class UserController {

    /**
     * 查询用户列表
     */
    @GetMapping("/list")
    @Log(title = "用户管理", businessType = BusinessType.QUERY)
    public ResultBean<Page<SysUser>> list(SysUser user) {
        // 查询逻辑
        return ResultBean.onSuccess(userService.selectUserList(user));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    public ResultBean add(@RequestBody SysUser user) {
        // 新增逻辑
        return ResultBean.onSuccess();
    }
}
```

### 2. 自定义日志存储实现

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
        // 可以保存到数据库
        operLogMapper.insertOperLog(operLog);

        // 或者发送到消息队列
        // kafkaTemplate.send("log-topic", JSON.toJSONString(operLog));
    }
}
```

## 配置说明

### 1. 依赖引入

在 pom.xml 中引入依赖：

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-common-log</artifactId>
</dependency>
```

### 2. 启用异步功能

在应用主类上添加@EnableAsync 注解：

```java
@EnableAsync
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 3. 自定义实现

要自定义日志处理逻辑，只需实现 AsyncLogService 接口并注册为 Spring Bean 即可：

```java
@Service
public class CustomAsyncLogServiceImpl implements AsyncLogService {
    @Async
    @Override
    public void saveSysLog(OperLog operLog) {
        // 自定义存储逻辑
    }
}
```

## 业务类型说明

日志模块支持以下业务操作类型：

1. **OTHER**：其它操作
2. **INSERT**：新增操作
3. **UPDATE**：修改操作
4. **DELETE**：删除操作
5. **GRANT**：授权操作
6. **EXPORT**：导出操作
7. **IMPORT**：导入操作
8. **FORCE**：强退操作
9. **GENCODE**：生成代码
10. **CLEAN**：清空数据

## 操作人类别

日志模块支持以下操作人类别：

1. **OTHER**：其它
2. **MANAGE**：后台用户
3. **MOBILE**：移动端用户

## 注意事项

1. 默认的 AsyncLogServiceImpl 只是一个示例实现，实际项目中需要自定义实现 AsyncLogService 接口
2. 根据项目需要，日志可以保存到数据库、日志文件、消息队列等不同位置
3. 异步处理可以减少日志记录对主业务的影响，但需要确保异步线程池配置合理
4. 在记录敏感操作时，注意规避敏感信息（如密码）的记录
5. 对于文件上传等请求，日志记录时要注意避免记录大量二进制数据

## 扩展建议

1. 可以扩展 BusinessType 枚举，增加更多业务操作类型
2. 可以通过实现 AsyncLogService 接口，支持日志的多种存储方式
3. 可以增加日志查询和导出功能，方便系统管理员查看和分析操作日志
4. 可以基于 ELK 或其他日志分析系统，构建更强大的日志分析功能
