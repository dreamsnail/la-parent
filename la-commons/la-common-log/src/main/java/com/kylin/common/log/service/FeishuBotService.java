package com.kylin.common.log.service;

/**
 * 飞书机器人服务接口
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
public interface FeishuBotService {
    
    /**
     * 发送错误告警消息到飞书
     * 
     * @param errorMessage 错误消息
     * @param traceId 链路追踪ID
     * @param className 类名
     * @param methodName 方法名
     * @param exception 异常信息
     */
    void sendErrorAlert(String errorMessage, String traceId, String className, String methodName, Throwable exception);
    
    /**
     * 发送文本消息到飞书
     * 
     * @param message 消息内容
     */
    void sendTextMessage(String message);
} 