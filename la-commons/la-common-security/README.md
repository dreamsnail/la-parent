# la-common-security 安全认证工具包

## 概述

la-common-security 是一个 Java 快速开发的安全认证工具包，基于 Spring Security 和 JWT 进行封装，提供了完整的用户认证、授权和会话管理功能。该模块简化了 Spring Security 的配置和使用，支持多种认证方式，实现了无状态的 JWT 令牌认证机制，使得开发人员可以专注于业务逻辑的实现，而不必深入了解安全框架的复杂性。

## 主要功能

### 1. 用户认证

- 基于 JWT 的认证机制
- 支持多种登录方式（用户名密码、验证码、第三方等）
- 灵活的认证策略配置
- 令牌自动续期机制

### 2. 权限控制

- 基于注解的权限控制
- URL 路径级别的权限管理
- 细粒度的方法级权限校验
- 自定义权限判断逻辑

### 3. 认证过滤器

- JWT Token 认证过滤器
- 登录认证过滤器
- 可扩展的过滤器链配置

### 4. 安全工具

- JWT 工具类
- 验证码生成工具
- 安全上下文工具
- 响应处理工具

### 5. 异常处理

- 统一的认证异常处理
- 访问拒绝处理
- 自定义异常类型和消息

## 核心组件

### 1. 配置类

- **SecurityConfig**：Spring Security 主配置类，配置安全策略
- **HttpSecurityConfig**：HTTP 安全配置，配置过滤器
- **CaptchaConfig**：验证码配置，定义验证码生成规则
- **SecurityProperties**：安全属性配置，管理安全相关参数
- **LoginProperties**：登录属性配置，管理登录相关参数

### 2. 过滤器

- **JwtTokenAuthenticationFilter**：JWT Token 认证过滤器，处理 Token 解析和验证
- **JwtLoginAuthenticationFilter**：登录认证过滤器，处理登录请求
- **TenantFilter**：租户过滤器，处理多租户场景

### 3. 领域模型

- **LoginUser**：登录用户信息，实现 UserDetails 接口
- **ClaimsInfo**：JWT Claims 信息，存储令牌相关数据

### 4. 工具类

- **JwtUtils**：JWT 生成和解析工具
- **SecurityUtils**：安全工具类，获取认证信息
- **KaptchaTextCreator**：验证码文本生成器
- **ResponseUtils**：HTTP 响应处理工具

### 5. 处理器

- **AccessDeniedHandlerImpl**：访问拒绝处理器
- **AuthenticationEntryPointImpl**：认证入口点
- **LogoutHandlerImpl**：注销处理器
- **LogoutSuccessHandlerImpl**：注销成功处理器

### 6. 服务接口

- **LoginHandlerFactory**：登录处理器工厂，管理多种登录方式
- **DemoPasswordLoginHandler**：演示密码登录处理器

## 使用示例

### 1. 基本配置

在 application.yml 中配置安全属性：

```yaml
kylin:
  security:
    # 忽略鉴权的 URL 列表
    ignore-urls:
      - /login
      - /logout
      - /captcha
      - /api/v1/auth/**
      - /actuator/**
      - /error
      - /doc.html
    # JWT 相关配置
    jwt:
      secret: your-secret-key
      expiration: 86400 # 24 小时
```

### 2. 登录认证示例

```java
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private LoginHandlerFactory loginHandlerFactory;

    /**
     * 用户名密码登录
     */
    @PostMapping("/login")
    public ResultBean login(@RequestBody LoginRequest request) {
        return loginHandlerFactory.getLoginHandler("password")
                .login(request.getUsername(), request.getPassword());
    }
}
```

### 3. 权限注解使用

```java
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    /**
     * 需要 ADMIN 角色才能访问
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResultBean listUsers() {
        // ...
    }

    /**
     * 需要 user:view 权限才能访问
     */
    @PreAuthorize("hasPermission('user:view')")
    @GetMapping("/{id}")
    public ResultBean getUser(@PathVariable Long id) {
        // ...
    }

    /**
     * 无需认证即可访问
     */
    @NoLogin
    @GetMapping("/public")
    public ResultBean getPublicInfo() {
        // ...
    }
}
```

### 4. 获取当前用户信息

```java
@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    @GetMapping
    public ResultBean getProfile() {
        // 获取当前登录用户
        LoginUser loginUser = SecurityUtils.getLoginUser();

        // 获取当前用户ID
        Long userId = SecurityUtils.getUserId();

        // 获取当前用户名
        String username = SecurityUtils.getUsername();

        // 判断是否有某权限
        boolean hasPermission = SecurityUtils.hasPermission("user:edit");

        // 判断是否有某角色
        boolean hasRole = SecurityUtils.hasRole("ADMIN");

        // ...
    }
}
```

### 5. 自定义登录处理器

```java
@Component
public class CustomLoginHandler implements LoginHandler {

    @Override
    public String getLoginType() {
        return "custom";
    }

    @Override
    public ResultBean login(Object... params) {
        // 自定义登录逻辑
        // ...

        // 创建用户信息
        LoginUser loginUser = LoginUser.builder()
                .userId(userId)
                .username(username)
                .permissions(permissions)
                .roles(roles)
                .build();

        // 生成 Token
        String token = TokenService.createToken(loginUser);

        // 返回结果
        return ResultBean.onSuccess(token);
    }
}
```

## 配置说明

### 1. 依赖引入

在 pom.xml 中引入依赖：

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-common-security</artifactId>
</dependency>
```

### 2. 安全属性配置

通过 application.yml 配置安全属性：

```yaml
kylin:
  security:
    # 忽略鉴权的 URL 列表
    ignore-urls:
      - /login
      - /logout
      - /captcha
    # JWT 配置
    jwt:
      secret: your-secret-key
      expiration: 86400
    # 登录配置
    login:
      # 登录重试次数
      retry-times: 5
      # 锁定时间（秒）
      lock-duration: 300
      # 验证码有效期（秒）
      captcha-expired: 60
```

### 3. 自定义安全配置

如需自定义安全配置，可以创建配置类：

```java
@Configuration
public class CustomSecurityConfig {

    @Bean
    public LoginHandler customLoginHandler() {
        return new CustomLoginHandler();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

## 常见问题

### 1. Token 过期处理

JWT Token 过期会抛出 TokenExpiredException 异常，可以通过自定义过滤器或者全局异常处理器来处理续期逻辑：

```java
@Component
@Order(-1)
public class TokenRefreshFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) {
        try {
            chain.doFilter(request, response);
        } catch (TokenExpiredException e) {
            // 获取原 Token
            String token = request.getHeader("Authorization");

            // 解析获取用户信息
            LoginUser loginUser = tokenService.parseToken(token);

            // 验证用户是否还有效
            if (userService.isValid(loginUser.getUserId())) {
                // 创建新 Token
                String newToken = tokenService.createToken(loginUser);

                // 设置响应头
                response.setHeader("New-Token", newToken);

                // 继续处理请求
                chain.doFilter(request, response);
                return;
            }

            // 用户无效，抛出异常
            throw e;
        }
    }
}
```

### 2. 跨域问题

跨域问题可以通过配置 CORS 过滤器解决：

```java
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
```

## 注意事项

1. JWT 密钥（secret）应当妥善保管，建议使用环境变量或加密配置
2. Token 过期时间应根据业务需求合理设置，避免过长导致安全风险或过短导致频繁登录
3. 敏感操作应当进行额外的安全验证，不能仅依赖 Token 验证
4. 生产环境中应启用 HTTPS，保障传输层安全
5. 定期检查和更新依赖库，及时修复安全漏洞

## 扩展建议

1. 可以扩展实现更多的登录方式，如短信验证码登录、第三方 OAuth2 登录等
2. 可以增加用户行为分析和风险控制功能，提高系统安全性
3. 可以集成 Spring Security OAuth2，实现完整的 OAuth2 授权服务
4. 可以添加二次验证机制，如双因素认证（2FA）
