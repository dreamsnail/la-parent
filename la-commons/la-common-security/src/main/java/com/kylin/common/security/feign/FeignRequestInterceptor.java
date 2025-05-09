package com.kylin.common.security.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

import static com.kylin.common.security.util.Constant.TOKEN_HEADER;

/**
 * feign 请求拦截器
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
@Component
public class FeignRequestInterceptor implements RequestInterceptor
{
    @Override
    public void apply(RequestTemplate requestTemplate)
    {

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            // 从当前请求中获取Authorization头
            String authorizationHeader = request.getHeader(TOKEN_HEADER);
            if (authorizationHeader != null) {
                // 将Authorization头添加到Feign请求中
                requestTemplate.header(TOKEN_HEADER, authorizationHeader);
            }
        }

//        System.out.println("这是我们自定义的请求拦截器");
        //统一设置成json格式的请求类型
//        requestTemplate.header("Content-type", "application/json");

//        SecurityContext securityContext = SecurityContextHolder.getContext();
//        Authentication authentication = securityContext.getAuthentication();
//        if (authentication != null && authentication.getDetails() instanceof UserDetails)
//        {
//            UserDetails dateils = (UserDetails) authentication.getDetails();
//            requestTemplate.header(HttpHeaders.AUTHORIZATION,
//                    String.format("%s %s", SecurityConstants.BEARER_TOKEN_TYPE, dateils.()));
//        }
    }
}