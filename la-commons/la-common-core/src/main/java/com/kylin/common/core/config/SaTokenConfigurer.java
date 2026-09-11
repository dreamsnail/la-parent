package com.kylin.common.core.config;

import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.fun.strategy.SaCorsHandleFunction;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Sa-Token 配置类
 */
@Configuration
@EnableConfigurationProperties(SaTokenProperties.class)
public class SaTokenConfigurer implements WebMvcConfigurer {

    /**
     * 默认不需要登录校验的路径。
     * <p>
     * 这里只放"框架自身必须公开"的路径（登录入口、验证码、错误页）。业务模块哪些接口对外公开，
     * 由项目自己通过 {@code la.security.interceptor.exclude-path-patterns} 决定。
     * <p>
     * 4.0 移除了原来的 {@code /oss/**}：它是 3.x 时代 la-common-oss 自带 OssController 的遗留
     * （那个 Controller 早已删除），但 la-cms 的 UploadController 恰好挂在 /oss 下，
     * 导致文件上传和对象存储直传凭证在所有下游项目里都变成了匿名可调用。
     * 框架默认值不应该替业务模块决定什么是公开的。
     */
    private static final List<String> DEFAULT_EXCLUDE_PATHS = Arrays.asList(
            "/", "/code", "/auth/login", "/error", "/favicon.ico"
    );

    @Autowired
    private SaTokenProperties saTokenProperties;

    // Sa-Token 参数配置，参考文档：https://sa-token.cc
    // 此配置会覆盖 application.yml 中的配置
    @Bean
    @Primary
    public SaTokenConfig getSaTokenConfigPrimary() {
        SaTokenConfig config = new SaTokenConfig();
        config.setTokenName("token"); // token 名称（同时也是 cookie 名称）
        config.setTimeout(30 * 24 * 60 * 60); // token 有效期（单位：秒），默认30天，-1代表永不过期
        config.setActiveTimeout(-1); // token 最低活跃频率（单位：秒），如果 token 超过此时间没有访问系统就会被冻结，默认-1 代表不限制，永不冻结
        config.setIsConcurrent(true); // 是否允许同一账号多地同时登录（为 true 时允许一起登录，为 false 时新登录挤掉旧登录）
        config.setIsShare(false); // 在多人登录同一账号时，是否共用一个 token （为 true 时所有登录共用一个 token，为 false 时每次登录新建一个 token）
        config.setTokenStyle("random-64"); // token 风格
        config.setIsLog(false); // 是否输出操作日志
        config.setTokenPrefix("Bearer"); // token提交前缀
        return config;
    }

    // 注册 Sa-Token 拦截器，打开注解式鉴权功能
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> excludePaths = new ArrayList<>(DEFAULT_EXCLUDE_PATHS);
        excludePaths.addAll(saTokenProperties.getExcludePathPatterns());

        // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验。
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns("/**")
                .excludePathPatterns(excludePaths).order(1);

        // 注册 Sa-Token 拦截器，打开注解式鉴权功能
        registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**").order(0);
    }

    /**
     * CORS 跨域处理策略
     */
    @Bean
    public SaCorsHandleFunction corsHandle() {
        return (req, res, sto) -> {
            res.
            // 允许指定域访问跨域资源
                    setHeader("Access-Control-Allow-Origin", "*")
                    // 允许所有请求方式
                    .setHeader("Access-Control-Allow-Methods", "POST, PUT, GET, OPTIONS, DELETE")
                    // 有效时间
                    .setHeader("Access-Control-Max-Age", "3600")
                    // 允许的header参数
                    .setHeader("Access-Control-Allow-Headers", "*");

            // 如果是预检请求，则立即返回到前端
            SaRouter.match(SaHttpMethod.OPTIONS)
                    .free(r -> System.out.println("--------OPTIONS预检请求，不做处理"))
                    .back();
        };
    }
}
