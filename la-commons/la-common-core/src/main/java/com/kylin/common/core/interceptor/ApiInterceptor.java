package com.kylin.common.core.interceptor;

import com.alibaba.fastjson2.JSON;
import com.kylin.common.core.annotation.JSONSerialized;
import com.kylin.common.core.annotation.JSONSerializedGroup;
import com.kylin.common.core.beans.ResultBean;
import org.apache.commons.lang3.ObjectUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import jakarta.servlet.http.HttpServletResponse;

/**
 * API请求接口统一拦截器
 *
 * @author wuhao
 * @version 1.0 - 2019/6/25
 */
@Component("apiInterceptor")
@Aspect
@Order(1)
public class ApiInterceptor {

    private Logger logger = LoggerFactory.getLogger("LOG_API");

    /**
     * 拦截app目录下的请求方法
     * @author wuhao
     * @since 1.0.0 - 2019/6/25
     */
    @Pointcut("execution( * com..controller..*(..)) && !@annotation(com.kylin.common.core.annotation.NoApiInterceptor)")
    public void apiInterceptor(){
        // Do nothing
    }

    @Around("apiInterceptor()")
    public ResultBean<Serializable> doBasicProfiling(ProceedingJoinPoint pjp) throws Throwable{
        long startTime = System.currentTimeMillis();
        ResultBean<Serializable> resultBean = null;
        try {
            // 请求参数
            Object[] params = pjp.getArgs();

            // 执行请求
            resultBean = (ResultBean<Serializable>) pjp.proceed(params);

            //设置序列化
            MethodSignature methodSignature = (MethodSignature) pjp.getSignature();
            Method method = methodSignature.getMethod();

            // 支持两种注解
            JSONSerializedGroup jsonFilter = method.getAnnotation(JSONSerializedGroup.class);
            if(jsonFilter != null){
                JSONSerialized[] jsonSerializeds = jsonFilter.value();
                resultBean.setJsonSerialized(jsonSerializeds);
            }

            // 序列化输出
            JSONSerialized jsonSerialized = method.getAnnotation(JSONSerialized.class);
            if(jsonSerialized != null){
                resultBean.setJsonSerialized(new JSONSerialized[]{jsonSerialized});
            }
        }catch (Throwable e){
            throw e;
        }finally {
            // 日志统计放在apifilter中处理，否则springsecurit里面的日志拦截不到
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if(!Objects.isNull(requestAttributes)) {
                HttpServletRequest request = requestAttributes.getRequest();
                //日志分类,可根据不用的属性分类日志
                String inParams = JSON.toJSONString(filterParams(pjp.getArgs(), request));
                String result = JSON.toJSONString(resultBean);
                logger.info("\n【接口名称】: {} \n【接口路径】：{} \n【接口入参】：{} \n【接口出参】：{} \n【接口耗时】：{} ms",
                        pjp.getSignature().getName(),
                        pjp.getStaticPart().getSignature().getDeclaringTypeName(),
                        inParams,
                        result,
                        (System.currentTimeMillis() - startTime));
            }
        }
        return  resultBean;
    }

    /**
     * 过滤掉 HttpServletRequest 和 HttpServletResponse 类型的参数，避免序列化时报错
     * @param params 原始参数数组
     * @param request 当前请求对象
     * @return 过滤后的参数
     * @author wuhao
     * @since 1.0.0
     */
    private Object filterParams(Object[] params, HttpServletRequest request) {
        if (ObjectUtils.isEmpty(params)) {
            return request.getParameterMap();
        }

        List<Object> filteredParams = new ArrayList<>();
        for (Object param : params) {
            if (!(param instanceof HttpServletRequest || param instanceof HttpServletResponse)) {
                filteredParams.add(param);
            }
        }

        return filteredParams.isEmpty() ? request.getParameterMap() : filteredParams.toArray();
    }


}
