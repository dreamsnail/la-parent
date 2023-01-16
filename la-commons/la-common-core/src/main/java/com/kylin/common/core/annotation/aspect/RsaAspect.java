package com.kylin.common.core.annotation.aspect;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kylin.common.core.beans.GlobalResultCode;
import com.kylin.common.core.exception.ServiceException;
import com.kylin.common.core.util.RSACoder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Rsa参数加密，切面处理类
 *
 * @author wuhao
 * @version 1.0 - 2019/6/24
 */
@Aspect
@Component
public class RsaAspect {

	/**
	 * RSA私钥
	 */
	private String privateKey = "123123";

	@Pointcut("@annotation(com.kylin.common.core.annotation.Rsa)")
	public void rsaPointCut() {
		// Do nothing because
	}

	@Around("rsaPointCut()")
	public Object around(ProceedingJoinPoint point) throws Throwable {

		Object[] params = point.getArgs();
		JSONObject rasParams = (JSONObject) params[0];

		String info = "";
		try {
			String reqParams = rasParams.getString("reqParams").replace(" ","+");
			info = new String(RSACoder.decryptByPrivateKey(reqParams , privateKey), StandardCharsets.UTF_8);
		}catch (Exception e){
			throw new ServiceException(GlobalResultCode.SERVICE_EXCEPTION.getCode(), "密钥错误！");
		}

		params[0] = JSON.parseObject(info);

		return point.proceed(params);
	}

}
