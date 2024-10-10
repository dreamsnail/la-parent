package com.kylin.common.saas.cache;

import com.kylin.common.saas.context.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * @author wuhao
 * @version 1.0 - 2024/2/27
 */
@Slf4j
@Aspect
@Component
public class RedisServiceAspect {

    @Pointcut("execution( * com.kylin.common.redis.service..*(..))")
    public void redisServicePointcut() {}

    @Around(value = "redisServicePointcut()")
    public Object around(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        Object[] args = proceedingJoinPoint.getArgs();
        String tenantId = TenantContextHolder.getContext().getTenantId();
        if (StringUtils.isNotEmpty(tenantId)) {
            String key = (String) args[0];
            // 将获取的值进行修改
            args[0] = String.format("%s:%s", tenantId, key);
            log.info("{}租户, {} == > {}", tenantId, key, args[0]);
            //将新的参数传入
            return proceedingJoinPoint.proceed(args);
        }
        return proceedingJoinPoint.proceed(args);
    }

//    @Before("redisServicePointcut()")
//    public void doBefore(JoinPoint joinPoint) {
//
//        try {
//            // 获取方法参数的名称列表
//            Signature signature = joinPoint.getSignature();
//            if (!(signature instanceof MethodSignature)) {
//                return;
//            }
//
//            MethodSignature methodSignature = (MethodSignature) signature;
//            // 假设key是第一个参数
//            String keyParamName = methodSignature.getParameterNames()[0];
//
//            // 获取方法参数的值
//            Object[] args = joinPoint.getArgs();
//            String tenantId = TenantContextHolder.getContext().getTenantId();
//            if (StringUtils.isNotEmpty(tenantId)) {
//                Field field = ReflectionUtils.findField(args[0].getClass(), keyParamName);
//                ReflectionUtils.makeAccessible(field);
//                String originalKey = (String) field.get(args[0]);
//                field.set(args[0], tenantId + ":" + originalKey);
//                log.info("{}租户新key: {}", tenantId, args[0]);
//            }
//        } catch (Throwable throwable) {
//            throwable.printStackTrace();
//        }
//    }

    @AfterReturning("redisServicePointcut()")
    public void doAfter(JoinPoint joinPoint) {
    }
}
