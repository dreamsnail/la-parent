package com.kylin.common.core.annotation.aspect;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.core.annotation.Rsa;
import com.kylin.common.core.beans.GlobalResultCode;
import com.kylin.common.core.config.RsaProperties;
import com.kylin.common.core.exception.ServiceException;
import com.kylin.common.core.util.RSACoder;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * Rsa参数加密，切面处理类
 *
 * 4.0：密钥不再硬编码在源码里，改由宿主应用通过 la.rsa.private-key/public-key 配置注入
 * （见 RsaProperties）。跳过校验的口令（x-rsa-pass）也不再有默认值，且无论配置了什么，
 * 生产环境（profile=prod）一律不允许跳过——环境隔离是第一道防线，不指望每个用到 @Rsa
 * 的地方都记得把 pass 留空。
 *
 * @author wuhao
 * @version 1.0 - 2019/6/24
 */
@Aspect
@Component
@EnableConfigurationProperties(RsaProperties.class)
public class RsaAspect {

	@Autowired
	private RsaProperties rsaProperties;

	@Autowired
	private Environment environment;

	@Pointcut("@annotation(com.kylin.common.core.annotation.Rsa)")
	public void rsaPointCut() {
		// Do nothing because
	}

	@Around("rsaPointCut()")
	public Object around(ProceedingJoinPoint pjp) throws Throwable {

		Object[] params = pjp.getArgs();
		JSONObject rasParams = (JSONObject) params[0];

		MethodSignature methodSignature = (MethodSignature) pjp.getSignature();
		Method method = methodSignature.getMethod();
		Rsa rsa = method.getAnnotation(Rsa.class);

		if(!isBypassAllowed(rsa)) {

			// 是否请求时效
			if(rsa.timeCheck()) {
				Long timestamp = rasParams.getLong("timestamp");
				if(timestamp != null && (System.currentTimeMillis() - timestamp) > rsa.period()) {
					throw new ServiceException(GlobalResultCode.RSA_TIME_EXCEPTION);
				}
			}

			String privateKey = rsaProperties.getPrivateKey();
			if(StringUtils.isBlank(privateKey)) {
				throw new ServiceException("RSA 私钥未配置，请在配置文件中设置 la.rsa.private-key");
			}

			String info;
			try {
				String reqParams = rasParams.getString("reqParams").replace(" ","+");
				info = new String(RSACoder.decryptByPrivateKey(reqParams , privateKey), StandardCharsets.UTF_8);
			}catch (Exception e){
				throw new ServiceException(GlobalResultCode.RSA_KEY_EXCEPTION);
			}


			params[0] = JSON.parseObject(info);
		}

		return pjp.proceed(params);
	}

	/**
	 * 判断这次请求是否允许跳过 RSA 解密：
	 * 1. 生产环境（profile=prod）无条件不允许跳过，不管配置/注解里写了什么；
	 * 2. 非生产环境下，只有 la.rsa.pass 配置了非空值，且和注解里声明的 pass()、
	 *    以及请求头 x-rsa-pass 三者一致时才允许跳过。
	 */
	private boolean isBypassAllowed(Rsa rsa) {
		if (environment.acceptsProfiles(Profiles.of("prod"))) {
			return false;
		}
		String configuredPass = rsaProperties.getPass();
		if (StringUtils.isBlank(configuredPass) || StringUtils.isBlank(rsa.pass())) {
			return false;
		}
		return configuredPass.equals(rsa.pass()) && configuredPass.equals(getRsaPassValue());
	}

	/** 获取头部中过滤ras校验的值 */
	private String getRsaPassValue() {
		RequestAttributes ra = RequestContextHolder.getRequestAttributes();
		ServletRequestAttributes sra = (ServletRequestAttributes)ra;
		HttpServletRequest request = sra.getRequest();
		return request.getHeader("x-rsa-pass");
	}

}
