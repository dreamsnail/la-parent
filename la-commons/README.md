# LA Commons 快速开发框架

## 概述

LA Commons 是一个基于 Java 的快速开发框架，提供了丰富的通用功能组件和工具包，旨在帮助开发人员提高开发效率，统一规范和简化常见操作。该框架由多个功能独立、互相配合的子模块组成，涵盖了从核心工具、数据处理、安全认证到第三方集成等多个方面。

## 子模块介绍

### 1. la-common-core - 通用核心工具包

提供了 Java 快速开发的核心工具包，包含基础实体定义、统一响应处理、异常处理机制、MyBatis-Plus 扩展、常用工具类等功能。作为整个框架的基础，涵盖了开发中常用的基础设施代码。

主要功能：

- 基础实体类（DataEntity、TreeEntity、Page 等）
- 统一响应处理（ResultBean、ResultCode）
- 异常处理机制
- MyBatis-Plus 扩展
- 常用工具类（ServletUtils、SpringUtils 等）
- 注解功能
- Web 配置
- 安全功能
- 拦截器

### 2. la-common-datascope - 数据权限工具包

提供了灵活的数据访问控制机制，通过注解和 AOP 方式在 SQL 查询执行前动态添加数据权限条件，确保用户只能访问其有权限的数据。

主要功能：

- 多种数据权限范围控制（全部数据、自定义数据、部门数据等）
- 基于用户角色的数据权限控制
- 基于 MyBatis-Plus 的拦截器实现
- 线程安全的数据权限上下文管理
- 基于 Redis 的角色数据权限配置缓存

### 3. la-common-log - 操作日志工具包

提供了完整的系统操作日志记录功能，通过 AOP 切面方式自动记录系统中被标记的接口操作，用于系统审计和问题排查。

主要功能：

- 自动记录系统接口调用情况
- 支持记录操作模块、操作类型、操作人类型等信息
- 基于 Spring 的@Async 注解实现异步日志处理
- 灵活的日志存储扩展机制
- 通过@Log 注解快速标记需要记录日志的方法

### 4. la-common-poi - 文档操作工具包

基于 EasyPoi 和 Apache POI 封装，提供简单、高效的 Excel 导入导出功能，支持注解方式定义 Excel 导出格式。

主要功能：

- 多种 Excel 导出方式（类映射、自定义字段导出）
- 统一的 Excel 样式处理
- 字典值自动转换
- 灵活的数据校验机制
- 支持导入导出时字典值和标签的互相转换

### 5. la-common-redis - 缓存工具包

基于 Spring Data Redis 进行封装，提供简单、易用的 Redis 操作接口，支持各种数据类型的缓存操作。

主要功能：

- 支持各种数据类型（String、List、Set、Map）的缓存操作
- 基于 FastJson2 的高性能序列化与反序列化
- Redis Key 的抽象接口，实现标准化命名
- 支持模块化的 Key 定义和管理
- 提供默认的过期时间配置

### 6. la-common-security - 安全认证工具包

基于 Spring Security 和 JWT 进行封装，提供了完整的用户认证、授权和会话管理功能，简化了 Spring Security 的配置和使用。

主要功能：

- 基于 JWT 的认证机制
- 支持多种登录方式
- 基于注解的权限控制
- JWT Token 认证过滤器
- 统一的认证异常处理
- 安全工具类（JwtUtils、SecurityUtils 等）

### 7. la-common-weixin - 微信开发工具包

提供了对微信公众号、小程序和微信支付等相关接口的封装，简化了微信开发流程。

主要功能：

- 微信小程序（登录认证、用户信息获取、小程序码生成等）
- 微信支付（JSAPI 支付、Native 支付、支付查询和退款等）
- 微信公众号（Access Token 获取、模板消息推送等）
- 工具类（微信加密数据解密、HTTP 请求封装等）

## 快速开始

### 1. 依赖引入

在项目的 pom.xml 中引入所需的模块依赖：

```xml
<dependencies>
    <!-- 核心工具包 -->
    <dependency>
        <groupId>com.kylin</groupId>
        <artifactId>la-common-core</artifactId>
    </dependency>

    <!-- 按需引入其他模块 -->
    <dependency>
        <groupId>com.kylin</groupId>
        <artifactId>la-common-security</artifactId>
    </dependency>

    <dependency>
        <groupId>com.kylin</groupId>
        <artifactId>la-common-redis</artifactId>
    </dependency>

    <!-- 其他模块... -->
</dependencies>
```

### 2. 基础配置

在 application.yml 中进行必要的配置：

```yaml
# 通用配置
server:
  port: 8080

spring:
  application:
    name: la-application

  # Redis配置
  redis:
    host: 127.0.0.1
    port: 6379
    database: 0

  # 数据库配置
  datasource:
    url: jdbc:mysql://localhost:3306/la?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8
    username: root
    password: password
    driver-class-name: com.mysql.cj.jdbc.Driver

# 安全配置
kylin:
  security:
    # 忽略鉴权的URL列表
    ignore-urls:
      - /login
      - /logout
      - /captcha
      - /api/v1/auth/**
    # JWT相关配置
    jwt:
      secret: your-secret-key
      expiration: 86400
```

### 3. 简单示例

#### 创建实体类

```java
import com.kylin.common.core.domain.DataEntity;

public class User extends DataEntity<User> {
    private String username;
    private String email;
    private String phoneNumber;

    // getter and setter methods
}
```

#### 创建 Controller

```java
import com.kylin.common.core.domain.ResultBean;
import com.kylin.common.log.annotation.Log;
import com.kylin.common.log.enums.BusinessType;
import com.kylin.common.security.annotation.PreAuthorize;

@RestController
@RequestMapping("/system/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 查询用户列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasPermission('system:user:list')")
    @Log(title = "用户管理", businessType = BusinessType.QUERY)
    public ResultBean list(User user) {
        return ResultBean.onSuccess(userService.selectUserList(user));
    }

    /**
     * 导出用户数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasPermission('system:user:export')")
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    public void export(HttpServletResponse response) throws IOException {
        List<User> list = userService.selectUserList(new User());

        EasyExcelUtil.exportExcel(
            list,                // 数据列表
            "用户数据",          // 标题
            "用户信息",          // sheet名称
            User.class,          // 映射类
            "用户数据导出",      // 文件名
            response);           // HttpServletResponse
    }
}
```

## 模块依赖关系

- la-common-core: 基础核心模块，被其他所有模块依赖
- la-common-datascope: 依赖核心模块，提供数据权限功能
- la-common-log: 依赖核心模块，提供操作日志功能
- la-common-poi: 依赖核心模块，提供 Excel 等文档操作功能
- la-common-redis: 依赖核心模块，提供缓存能力
- la-common-security: 依赖核心模块和 Redis 模块，提供安全认证功能
- la-common-weixin: 依赖核心模块，提供微信相关功能

## 开发规范

1. 实体类继承 DataEntity 或 TreeEntity，统一基础字段
2. API 接口返回统一使用 ResultBean 包装
3. 遵循异常处理机制，避免直接抛出原生异常
4. 使用@Log 注解记录关键操作
5. 使用@PreAuthorize 注解控制接口权限
6. 使用@DataScope 注解控制数据权限
7. 缓存操作统一使用 RedisService
8. Excel 导入导出统一使用 EasyExcelUtil

## 最佳实践

1. 合理使用框架提供的工具类，避免重复造轮子
2. 使用统一的异常处理机制，确保异常信息清晰可追踪
3. 敏感操作添加日志记录，便于后期审计和问题排查
4. 合理设置缓存过期时间，避免缓存雪崩和穿透问题
5. 按照权限设计原则，对接口和数据进行适当的权限控制
6. 使用 JWT 令牌机制实现无状态认证，提高系统扩展性
7. 微信开发中谨慎处理用户敏感信息，遵循最小权限原则

## 常见问题

1. 缓存相关问题（缓存穿透、缓存击穿、缓存雪崩）的解决方案
2. Token 过期续期处理方案
3. 大数据量 Excel 导出的性能优化建议
4. 跨域问题的处理方法
5. 敏感数据加密存储的实践建议

## 开发示例

### 1. 核心工具使用示例

#### ResultBean 统一返回对象

```java
// 成功返回
return ResultBean.onSuccess();
return ResultBean.onSuccess(data);
return ResultBean.onSuccess("操作成功", data);

// 失败返回
return ResultBean.onFail("操作失败");
return ResultBean.onFail(GlobalResultCode.PARAM_ERROR);

// 自定义状态码
return ResultBean.builder()
        .code(CustomResultCode.BUSINESS_ERROR.getCode())
        .message(CustomResultCode.BUSINESS_ERROR.getMsg())
        .build();
```

#### 异常处理

```java
// 业务异常
if (user == null) {
    throw new ServiceException("用户不存在");
}

// 参数校验异常
if (StringUtils.isEmpty(username)) {
    throw new CheckException("用户名不能为空");
}

// 全局异常处理（已配置，无需手动处理）
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ServiceException.class)
    public ResultBean handleServiceException(ServiceException e) {
        // 处理业务异常
        return ResultBean.onFail(e.getMessage());
    }
}
```

### 2. 数据权限示例

#### 配置数据权限

```java
@Service
public class UserServiceImpl implements UserService {

    /**
     * 查询用户列表，应用数据权限
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUserList(SysUser user) {
        return userMapper.selectUserList(user);
    }
}
```

#### Mapper 方法

```java
@Mapper
public interface UserMapper {
    /**
     * 查询用户列表
     * 数据权限过滤会自动添加到SQL中，无需手动处理
     */
    List<SysUser> selectUserList(SysUser user);
}
```

#### 映射文件

```xml
<select id="selectUserList" resultType="SysUser">
    select u.*, d.dept_name
    from sys_user u
    left join sys_dept d on u.dept_id = d.dept_id
    where u.delete_flag = 0
    <!-- 数据权限过滤条件会自动添加到这里 -->
</select>
```

### 3. 操作日志示例

#### 记录操作日志

```java
@RestController
@RequestMapping("/system/config")
public class ConfigController {

    /**
     * 修改配置
     */
    @PutMapping
    @PreAuthorize("hasPermission('system:config:edit')")
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    public ResultBean edit(@RequestBody SysConfig config) {
        return ResultBean.onSuccess(configService.updateConfig(config));
    }

    /**
     * 删除配置
     */
    @DeleteMapping("/{configIds}")
    @PreAuthorize("hasPermission('system:config:remove')")
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    public ResultBean remove(@PathVariable Long[] configIds) {
        configService.deleteConfigByIds(configIds);
        return ResultBean.onSuccess();
    }
}
```

#### 自定义日志实现

```java
@Service
public class CustomAsyncLogServiceImpl implements AsyncLogService {

    @Autowired
    private SysOperLogMapper operLogMapper;

    @Async
    @Override
    public void saveSysLog(OperLog operLog) {
        // 保存日志到数据库
        operLogMapper.insertOperLog(operLog);

        // 也可以选择发送到消息队列
        // kafkaTemplate.send("log-topic", JSON.toJSONString(operLog));
    }
}
```

### 4. Excel 导入导出示例

#### 定义导出实体

```java
@Data
public class UserExport {

    @Excel(name = "用户编号", width = 15)
    private Long userId;

    @Excel(name = "用户名称", width = 20)
    private String userName;

    @Excel(name = "用户邮箱", width = 30)
    private String email;

    @Excel(name = "手机号码", width = 15)
    private String phonenumber;

    @Excel(name = "部门名称", width = 20)
    private String deptName;

    @Excel(name = "创建时间", width = 30, format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "用户状态", width = 15, dict = "sys_normal_disable")
    private String status;
}
```

#### 导出方法

```java
/**
 * 导出用户数据
 */
@GetMapping("/export")
@PreAuthorize("hasPermission('system:user:export')")
@Log(title = "用户管理", businessType = BusinessType.EXPORT)
public void export(HttpServletResponse response, SysUser user) throws IOException {
    List<UserExport> list = userService.selectUserExportList(user);

    // 使用工具类导出Excel
    EasyExcelUtil.exportExcel(
        list,                  // 数据列表
        "用户数据",            // 标题
        "用户信息",            // sheet名称
        UserExport.class,      // 映射类
        "用户列表",            // 文件名
        response);             // HttpServletResponse
}
```

#### 导入方法

```java
/**
 * 导入用户数据
 */
@PostMapping("/import")
@PreAuthorize("hasPermission('system:user:import')")
@Log(title = "用户管理", businessType = BusinessType.IMPORT)
public ResultBean importUser(MultipartFile file) throws Exception {
    // 导入Excel文件
    List<UserImport> userList = EasyExcelUtil.importExcel(file, UserImport.class);

    // 处理导入数据
    String message = userService.importUser(userList);

    return ResultBean.onSuccess(message);
}
```

### 5. Redis 缓存示例

#### 基本操作

```java
@Service
public class CacheService {

    @Autowired
    private RedisService redisService;

    /**
     * 缓存用户信息
     */
    public void cacheUser(String userId, UserInfo userInfo) {
        // 存储对象，设置过期时间为1小时
        redisService.setCacheObject("user:info:" + userId, userInfo, 3600);
    }

    /**
     * 获取用户信息
     */
    public UserInfo getUser(String userId) {
        return redisService.getCacheObject("user:info:" + userId);
    }

    /**
     * 缓存列表数据
     */
    public void cacheList(String key, List<Object> dataList) {
        redisService.setCacheList(key, dataList);
    }

    /**
     * 获取列表数据
     */
    public List<Object> getList(String key) {
        return redisService.getCacheList(key);
    }

    /**
     * 缓存Map数据
     */
    public void cacheMap(String key, Map<String, Object> dataMap) {
        redisService.setCacheMap(key, dataMap);
    }
}
```

#### 使用 Redis Key 定义

```java
public enum SystemRedisKeys implements AbstractRedisKeys {

    /** 系统配置 */
    SYS_CONFIG("sys:config:", 24 * 60 * 60L),

    /** 用户信息 */
    USER_INFO("user:info:", 30 * 60L),

    /** 验证码 */
    CAPTCHA("captcha:", 2 * 60L);

    private final String prefix;
    private final Long expireTime;

    SystemRedisKeys(String prefix, Long expireTime) {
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
public void saveConfig(String configKey, String configValue) {
    String key = SystemRedisKeys.SYS_CONFIG.key(configKey);
    redisService.setCacheObject(key, configValue, SystemRedisKeys.SYS_CONFIG.expireTime());
}
```

### 6. 安全认证示例

#### 权限注解使用

```java
@RestController
@RequestMapping("/system/role")
public class RoleController {

    /**
     * 需要角色权限
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('admin')")
    public ResultBean list(SysRole role) {
        return ResultBean.onSuccess(roleService.selectRoleList(role));
    }

    /**
     * 需要特定权限
     */
    @GetMapping("/{roleId}")
    @PreAuthorize("hasPermission('system:role:query')")
    public ResultBean getInfo(@PathVariable Long roleId) {
        return ResultBean.onSuccess(roleService.selectRoleById(roleId));
    }

    /**
     * 无需认证
     */
    @NoLogin
    @GetMapping("/available")
    public ResultBean getAvailableRoles() {
        return ResultBean.onSuccess(roleService.selectAvailableRoles());
    }
}
```

#### 获取当前用户信息

```java
@Service
public class UserInfoService {

    /**
     * 获取当前用户信息
     */
    public UserInfo getCurrentUserInfo() {
        // 获取当前登录用户
        LoginUser loginUser = SecurityUtils.getLoginUser();

        // 获取用户ID
        Long userId = SecurityUtils.getUserId();

        // 获取用户名
        String username = SecurityUtils.getUsername();

        // 判断是否有权限
        boolean hasPermission = SecurityUtils.hasPermission("system:user:list");

        // 判断是否有角色
        boolean isAdmin = SecurityUtils.hasRole("admin");

        // 构建并返回用户信息
        return buildUserInfo(loginUser);
    }
}
```

#### 自定义登录处理

```java
@Component
public class SmsLoginHandler implements LoginHandler {

    @Override
    public String getLoginType() {
        return "sms";
    }

    @Override
    public ResultBean login(Object... params) {
        String phone = (String) params[0];
        String code = (String) params[1];

        // 验证码校验逻辑
        // ...

        // 获取用户信息
        SysUser user = userService.selectUserByPhone(phone);

        // 用户不存在则创建
        if (user == null) {
            user = createUserByPhone(phone);
        }

        // 创建登录用户
        LoginUser loginUser = buildLoginUser(user);

        // 生成token
        String token = tokenService.createToken(loginUser);

        // 返回token
        return ResultBean.onSuccess(token);
    }
}
```

### 7. 微信开发示例

#### 小程序登录

```java
@RestController
@RequestMapping("/api/wx/auth")
public class WxAuthController {

    @Value("${wx.miniapp.appid}")
    private String appId;

    @Value("${wx.miniapp.secret}")
    private String appSecret;

    /**
     * 小程序登录
     */
    @PostMapping("/login")
    public ResultBean login(@RequestParam String code) {
        // 通过code获取openid和session_key
        JSONObject result = AuthorizeService.codeToSession(appId, appSecret, code);

        String openid = result.getString("openid");
        String sessionKey = result.getString("session_key");

        // 查询用户信息
        WxUser user = wxUserService.getUserByOpenid(openid);

        // 用户不存在则创建
        if (user == null) {
            user = wxUserService.createUser(openid);
        }

        // 生成自定义登录态
        String token = wxUserService.generateToken(user);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", user);

        return ResultBean.onSuccess(data);
    }
}
```

#### 发送微信模板消息

```java
@Service
public class WxMessageService {

    @Autowired
    private AccessTokeService accessTokenService;

    /**
     * 发送订单支付成功通知
     */
    public void sendPaySuccessNotice(String openid, String orderId, String amount) {
        // 获取接口调用凭证
        String accessToken = accessTokenService.getAccessToken();

        // 构建模板消息
        Template template = new Template();
        template.setTouser(openid);
        template.setTemplate_id("template-id-xxxxx");
        template.setUrl("https://www.example.com/order/" + orderId);

        // 设置模板数据
        JSONObject data = new JSONObject();

        // 订单编号
        JSONObject orderNo = new JSONObject();
        orderNo.put("value", orderId);
        orderNo.put("color", "#173177");
        data.put("keyword1", orderNo);

        // 支付金额
        JSONObject amountObj = new JSONObject();
        amountObj.put("value", amount + "元");
        amountObj.put("color", "#173177");
        data.put("keyword2", amountObj);

        // 支付时间
        JSONObject time = new JSONObject();
        time.put("value", DateTimeUtils.getNowDate());
        time.put("color", "#173177");
        data.put("keyword3", time);

        template.setData(data);

        // 发送模板消息
        TemplateService.send(template, accessToken);
    }
}
```

#### 微信支付

```java
@Service
public class WxPayService {

    @Value("${wx.pay.appid}")
    private String appid;

    @Value("${wx.pay.mchid}")
    private String mchid;

    @Value("${wx.pay.key}")
    private String key;

    @Value("${wx.pay.notifyUrl}")
    private String notifyUrl;

    /**
     * 创建小程序支付订单
     */
    public Map<String, String> createOrder(String openid, String orderId, BigDecimal amount, String description) {
        // 构建支付参数
        JsApiOrderParams params = new JsApiOrderParams();
        params.setAppid(appid);
        params.setMchid(mchid);
        params.setOutTradeNo(orderId);
        params.setDescription(description);
        params.setNotifyUrl(notifyUrl);
        // 金额转为分
        params.setAmount(amount.multiply(new BigDecimal("100")).longValue());
        params.setOpenid(openid);

        // 调用统一下单API
        JSONObject result = PayV3Service.unifiedOrder(params, getAuthorization());

        // 处理返回结果，构建小程序支付参数
        Map<String, String> payParam = buildMiniAppPayParams(result, orderId);

        return payParam;
    }

    /**
     * 处理支付回调
     */
    @PostMapping("/notify")
    public String handlePayNotify(@RequestBody String notifyData) {
        // 验证签名
        boolean verify = PayService.validateSign(notifyData, key);

        if (verify) {
            // 解析回调数据
            JSONObject notifyObj = JSONObject.parseObject(notifyData);
            String orderId = notifyObj.getString("out_trade_no");
            String tradeNo = notifyObj.getString("transaction_id");

            // 更新订单状态
            orderService.updateOrderPaid(orderId, tradeNo);

            // 返回成功
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        }

        // 验证失败
        return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[签名验证失败]]></return_msg></xml>";
    }
}
```

## 贡献指南

1. 遵循代码规范和注释规范，保持代码一致性
2. 添加新功能时注意与现有功能的兼容性
3. 修改核心功能时需谨慎，可能影响所有依赖该模块的项目
4. 提交代码前进行充分测试，确保功能正常
5. 编写清晰的文档，便于其他开发人员理解和使用
