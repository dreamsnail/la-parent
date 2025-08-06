package com.kylin.common.log.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 飞书机器人服务实现类
 * 基于飞书自定义机器人API实现消息推送
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
@Service
public class FeishuBotServiceImpl implements FeishuBotService {
    
    private static final Logger logger = LoggerFactory.getLogger(FeishuBotServiceImpl.class);
    
    /**
     * 飞书机器人Webhook地址
     * 需要在application.yml中配置：la.log.feishu.bot.webhook
     */
    @Value("${la.log.feishu.bot.webhook:}")
    private String webhook;
    
    /**
     * 是否启用飞书告警
     * 需要在application.yml中配置：la.log.feishu.bot.enabled
     */
    @Value("${la.log.feishu.bot.enabled:false}")
    private boolean enabled;
    
    /**
     * 应用名称
     */
    @Value("${spring.application.name:unknown}")
    private String applicationName;
    
    /**
     * 服务器环境
     */
    @Value("${spring.profiles.active:unknown}")
    private String environment;
    
    @Override
    public void sendErrorAlert(String errorMessage, String traceId, String className, String methodName, Throwable exception) {
        if (!enabled || webhook == null || webhook.trim().isEmpty()) {
            logger.debug("飞书机器人未启用或webhook未配置，跳过发送错误告警");
            return;
        }
        
        try {
            String content = buildErrorAlertContent(errorMessage, traceId, className, methodName, exception);
            sendMessage(content);
        } catch (Exception e) {
            logger.error("发送飞书错误告警失败", e);
        }
    }
    
    @Override
    public void sendTextMessage(String message) {
        if (!enabled || webhook == null || webhook.trim().isEmpty()) {
            logger.debug("飞书机器人未启用或webhook未配置，跳过发送消息");
            return;
        }
        
        try {
            JSONObject content = new JSONObject();
            content.put("msg_type", "text");
            
            JSONObject textContent = new JSONObject();
            textContent.put("text", message);
            content.put("content", textContent);
            
            sendHttpRequest(content.toJSONString());
        } catch (Exception e) {
            logger.error("发送飞书文本消息失败", e);
        }
    }
    
    /**
     * 构建错误告警消息内容
     */
    private String buildErrorAlertContent(String errorMessage, String traceId, String className, String methodName, Throwable exception) {
        StringBuilder content = new StringBuilder();
        
        // 按照用户指定的格式构建消息
        content.append("项目名称：").append(applicationName).append("\n");
        content.append("类名方法：").append(formatClassMethod(className, methodName)).append("\n");
        content.append("链路编号：").append(traceId != null && !traceId.trim().isEmpty() ? traceId : "无").append("\n\n");
        
        content.append("错误信息： ").append(errorMessage != null ? errorMessage : "无错误信息").append("\n\n");
        
        // 异常堆栈
        if (exception != null) {
            content.append("异常堆栈： ").append(getStackTrace(exception, 15)); // 显示更多堆栈信息
        } else {
            content.append("异常堆栈： 无");
        }
        
        // 构建飞书消息格式
        JSONObject message = new JSONObject();
        message.put("msg_type", "text");
        
        JSONObject textContent = new JSONObject();
        textContent.put("text", content.toString());
        message.put("content", textContent);
        
        return message.toJSONString();
    }
    
    /**
     * 格式化类名和方法名
     */
    private String formatClassMethod(String className, String methodName) {
        if (className == null && methodName == null) {
            return "unknown(unknown)";
        }
        
        // 简化类名，只保留最后一级
        String simpleClassName = className;
        if (className != null && className.contains(".")) {
            simpleClassName = className.substring(className.lastIndexOf(".") + 1);
        }
        
        return String.format("%s(%s)", 
            simpleClassName != null ? simpleClassName : "unknown",
            methodName != null ? methodName : "unknown");
    }
    
    /**
     * 发送消息
     */
    private void sendMessage(String content) {
        try {
            sendHttpRequest(content);
        } catch (Exception e) {
            logger.error("发送飞书消息失败", e);
        }
    }
    
    /**
     * 发送HTTP请求到飞书
     */
    private void sendHttpRequest(String content) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(webhook);
            httpPost.setHeader("Content-Type", "application/json; charset=utf-8");
            
            StringEntity entity = new StringEntity(content, "UTF-8");
            httpPost.setEntity(entity);
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity responseEntity = response.getEntity();
                String responseStr = EntityUtils.toString(responseEntity, "UTF-8");
                
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode == 200) {
                    logger.debug("飞书消息发送成功，响应: {}", responseStr);
                } else {
                    logger.warn("飞书消息发送失败，状态码: {}, 响应: {}", statusCode, responseStr);
                }
            }
        }
    }
    
    /**
     * 获取异常堆栈信息（限制行数）
     */
    private String getStackTrace(Throwable throwable, int maxLines) {
        try {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            
            String[] lines = sw.toString().split("\n");
            StringBuilder result = new StringBuilder();
            
            int lineCount = Math.min(lines.length, maxLines);
            for (int i = 0; i < lineCount; i++) {
                result.append(lines[i]);
                if (i < lineCount - 1) {
                    result.append("\n");
                }
            }
            
            if (lines.length > maxLines) {
                result.append("\n... (").append(lines.length - maxLines).append(" more lines)");
            }
            
            return result.toString();
        } catch (Exception e) {
            return "获取堆栈信息失败: " + e.getMessage();
        }
    }
} 