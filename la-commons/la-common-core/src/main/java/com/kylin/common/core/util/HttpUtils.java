/**
 * Copyright (c) 2013-Now http://jeesite.com All rights reserved.
 */
package com.kylin.common.core.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.ConnectTimeoutException;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.entity.mime.FileBody;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.entity.mime.StringBody;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.apache.hc.core5.util.Timeout;

import javax.net.ssl.SSLContext;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

/**
 * HTTP客户端工具类（支持HTTPS）
 * @author ThinkGem
 * @version 2017-3-27
 */
@Slf4j
public class HttpUtils {

	private HttpUtils() {
		throw new IllegalStateException("Utility class");
	}

	/** 默认超时时间：60秒 */
	private static final long REQUEST_TIMEOUT = 60000L;

	/**
	 * get请求
	 * @param url 接口地址
	 * @return
	 * @author wuhao
	 * @version 1.0.0 - 2023/3/25
	 */
	public static String get(String url) {
		return get(url, REQUEST_TIMEOUT);
	}

	/**
	 * get请求
	 * @param url 接口地址
	 * @param timeout 超时时间，单位：秒
	 * @return  
	 * @author wuhao
	 * @version 1.0.0 - 2023/3/25
	 */
	public static String get(String url, long timeout) {
		HttpGet httpGet = new HttpGet(url);
		RequestConfig requestConfig = RequestConfig.custom().setConnectionRequestTimeout(Timeout.ofMilliseconds(timeout)).build();
		httpGet.setConfig(requestConfig);
		return executeRequest(httpGet);
	}


	/**
	 * post请求
	 * @param url 请求地址
	 * @param jsonData json数据
	 * @return
	 * @author wuhao
	 * @version 1.0.0 - 2023/3/25
	 */
	public static String post(String url, JSONObject jsonData) {
		return post(url, jsonData, REQUEST_TIMEOUT);
	}

	/**
	 * post请求
	 * @param url 请求地址
	 * @param jsonData json数据
	 * @param timeout 超时时间，单位：秒
	 * @return
	 * @author wuhao
	 * @version 1.0.0 - 2023/3/25
	 */
	public static String post(String url, JSONObject jsonData, long timeout) {
		HttpPost httpPost = new HttpPost(url);
		RequestConfig requestConfig = RequestConfig.custom().setConnectionRequestTimeout(Timeout.ofMilliseconds(timeout)).build();
		httpPost.setConfig(requestConfig);
		// 请求数据
		StringEntity stringEntity = new StringEntity(jsonData.toString(), ContentType.APPLICATION_JSON, StandardCharsets.UTF_8.toString(), false);
		httpPost.setEntity(stringEntity);
		return executeRequest(httpPost);
	}

	/**
	 * 上传文件
	 * @param url 上传地址
	 * @param file 二进制文件
	 * @param dataMap formData内容
	 * @return  
	 * @author wuhao
	 * @version 1.0.0 - 2023/3/25
	 */
	public static String upload(String url, File file, Map<String, String> dataMap) {
		HttpPost httpPost = new HttpPost(url);

		MultipartEntityBuilder reqEntityBuilder = MultipartEntityBuilder.create();
		if (dataMap != null){
			for (Map.Entry<String, String> entry : dataMap.entrySet()) {
				reqEntityBuilder.addPart(entry.getKey(),new StringBody(entry.getValue(), ContentType.create(
											 "text/plain", StandardCharsets.UTF_8)));
			}
		}
		// 把文件转成流对象FileBody
		FileBody bin = new FileBody(file);
		reqEntityBuilder.addPart("file", bin);
		httpPost.setEntity(reqEntityBuilder.build());

		return executeRequest(httpPost);
	}


	/**
	 * 执行http请求
	 * @param httpRequest 对象
	 * @return  
	 * @author wuhao
	 * @version 1.0.0 - 2023/3/25
	 */
	private static String executeRequest(ClassicHttpRequest httpRequest) {
		String result = "";
		CloseableHttpClient httpClient = createHttpClient();
		CloseableHttpResponse response = null;
		try {
			response = httpClient.execute(httpRequest);

			// 获取响应对象
			HttpEntity resEntity = response.getEntity();
			if (resEntity != null) {
				// 打印响应长度
				log.debug("Response content length: " + resEntity.getContentLength());
				// 打印响应内容
				result= EntityUtils.toString(resEntity, StandardCharsets.UTF_8);
			}

			// 销毁
			EntityUtils.consume(resEntity);
		}catch ( ConnectTimeoutException ce) {
			result = "{\"resCode\":\"1\",\"resMsg\":\"接口超时\"}";
		}catch (Exception e) {
			result = "{\"resCode\":\"-1\",\"resMsg\":\"系统未知异常\"}";
			e.printStackTrace();
		}
		finally {
			try {
				if(response != null){
					response.close();
				}
				httpClient.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return result;
	}

	/**
	 * 创建httpclient对象
	 * @return
	 * @author wuhao
	 * @version 1.0.0 - 2023/3/25
	 */
	private static CloseableHttpClient createHttpClient() {
		CloseableHttpClient httpClient;
		// 设置超时时间
		RequestConfig config = RequestConfig.custom()
				.setConnectionRequestTimeout(Timeout.ofMilliseconds(REQUEST_TIMEOUT))
				.setResponseTimeout(Timeout.ofMilliseconds(REQUEST_TIMEOUT)).build();
		// httpclient5经测试不设置支持ssl，也能调用https接口
		try {
			httpClient = HttpClients.custom().setDefaultRequestConfig(config)
					.setConnectionManager(getHttpClientConnectionManager()).build();
		} catch (KeyManagementException | NoSuchAlgorithmException | KeyStoreException e) {
			httpClient = HttpClients.createDefault();
			e.printStackTrace();
		}
		return httpClient;
	}

	private static HttpClientConnectionManager getHttpClientConnectionManager()
			throws NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
		// 设置连接池最大连接数1000,最大并发数200，及支持ssl,tls
		return PoolingHttpClientConnectionManagerBuilder.create().setMaxConnTotal(1000).setMaxConnPerRoute(200)
				.setSSLSocketFactory(getSslConnectionSocketFactory()).build();
	}


	/**
	 * 支持SSL
	 *
	 * @return SSLConnectionSocketFactory
	 */
	private static SSLConnectionSocketFactory getSslConnectionSocketFactory()
			throws NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
		TrustStrategy acceptingTrustStrategy = (x509Certificates, s) -> true;
		SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, acceptingTrustStrategy).build();
		return new SSLConnectionSocketFactory(sslContext, new NoopHostnameVerifier());
	}
}
