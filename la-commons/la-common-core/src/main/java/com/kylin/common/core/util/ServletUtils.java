/**
 * Copyright (c) 2013-Now http://jeesite.com All rights reserved.
 */
package com.kylin.common.core.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Objects;

/**
 * Http与Servlet工具类.
 * @author ThinkGem
 * @version 2014-8-19
 */
public class ServletUtils {

	private ServletUtils() {
		throw new IllegalStateException("Utility class");
	}

	/**
	 * 获取String参数
	 */
	public static String getParameter(String name)
	{
		HttpServletRequest request = getRequest();
		if(Objects.isNull(request)) {
			return null;
		}
		return request.getParameter(name);
	}

	/**
	 * 获取String参数
	 */
	public static String getParameter(String name, String defaultValue)
	{
		String value = getParameter(name);
		if(StringUtils.isNotBlank(value)) {
			return value;
		}
		return defaultValue;
	}

	/**
	 * 获取Integer参数
	 */
	public static Integer getParameterToInt(String name)
	{
		try {
			HttpServletRequest request = getRequest();
			if(!Objects.isNull(request)) {
				String value = request.getParameter(name);
				return Integer.parseInt(value);
			}
		}catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 获取Integer参数
	 */
	public static Integer getParameterToInt(String name, Integer defaultValue)
	{
		Integer value = getParameterToInt(name);
		if(Objects.isNull(value)) {
			return defaultValue;
		}
		return value;
	}

	
	/**
	 * 获取当前请求对象
	 * web.xml: <listener><listener-class>
	 * 	org.springframework.web.context.request.RequestContextListener
	 * 	</listener-class></listener>
	 */
	public static HttpServletRequest getRequest(){
		try{
			ServletRequestAttributes requestAttributes  = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
			return requestAttributes.getRequest();
		}catch(Exception e){
			return null;
		}
	}
	
	/**
	 * 获取当前相应对象
	 * web.xml: <filter><filter-name>requestContextFilter</filter-name><filter-class>
	 * 	org.springframework.web.filter.RequestContextFilter</filter-class></filter><filter-mapping>
	 * 	<filter-name>requestContextFilter</filter-name><url-pattern>/*</url-pattern></filter-mapping>
	 */
	public static HttpServletResponse getResponse(){
		HttpServletResponse response = null;
		try{
			response = ((ServletRequestAttributes)RequestContextHolder.currentRequestAttributes()).getResponse();
			if (response == null){
				return null;
			}
		}catch(Exception e){
			return null;
		}
		return response;
	}

	public static HttpServletRequest getHttpServletRequest() {

		ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if(Objects.isNull(requestAttributes)) {
			return null;
		}
		return requestAttributes.getRequest();
	}
}
