package com.kylin.common.log.appender;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import com.kylin.common.log.configure.ApplicationContextHolder;
import com.kylin.common.log.service.FeishuBotService;
import com.kylin.common.log.util.TraceUtils;

/**
 * 飞书日志Appender
 * 自动拦截ERROR级别的日志并发送到飞书机器人
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
public class FeishuLogAppender extends AppenderBase<ILoggingEvent> {
    
    private FeishuBotService feishuBotService;
    private boolean initialized = false;
    
    @Override
    public void start() {
        System.out.println("FeishuLogAppender starting...");
        super.start();
        // 不在这里初始化，而是延迟到第一次使用时初始化
    }
    
    @Override
    protected void append(ILoggingEvent event) {
        // 只处理ERROR级别的日志
        if (event.getLevel().isGreaterOrEqual(ch.qos.logback.classic.Level.ERROR)) {
            try {
                // 延迟初始化FeishuBotService
                if (!initialized) {
                    initFeishuBotService();
                }
                
                if (feishuBotService != null) {
                    sendErrorAlert(event);
                } else {
                    System.err.println("FeishuBotService未初始化，跳过飞书告警");
                }
            } catch (Exception e) {
                // 避免在日志处理中出现循环错误，只打印到控制台
                System.err.println("发送飞书告警失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 发送错误告警
     */
    private void sendErrorAlert(ILoggingEvent event) {
        // 从事件的MDC中获取链路追踪ID
        String traceId = null;
        if (event.getMDCPropertyMap() != null) {
            traceId = event.getMDCPropertyMap().get("traceId");
        }
        
        // 如果MDC中没有，尝试通过TraceUtils获取
        if (traceId == null || traceId.trim().isEmpty()) {
            traceId = TraceUtils.getCurrentTraceId();
        }
        
        // 获取错误信息
        String errorMessage = event.getFormattedMessage();
        String loggerName = event.getLoggerName();
        
        // 提取类名和方法名
        String className = loggerName;
        String methodName = "unknown";
        
        // 从调用栈中提取方法信息
        StackTraceElement[] callerData = event.getCallerData();
        if (callerData != null && callerData.length > 0) {
            StackTraceElement caller = callerData[0];
            className = caller.getClassName();
            methodName = caller.getMethodName();
        }
        
        // 获取异常信息
        Throwable throwable = null;
        if (event.getThrowableProxy() != null) {
            // 这里需要从ThrowableProxy中获取原始异常
            try {
                throwable = (Throwable) event.getThrowableProxy().getClass()
                    .getMethod("getThrowable")
                    .invoke(event.getThrowableProxy());
            } catch (Exception e) {
                // 如果无法获取原始异常，创建一个包含堆栈信息的异常
                throwable = new RuntimeException(event.getThrowableProxy().getMessage());
            }
        }
        
        // 异步发送告警，避免阻塞主线程
        try {
            feishuBotService.sendErrorAlert(errorMessage, traceId, className, methodName, throwable);
            System.out.println("飞书告警发送成功，traceId: " + traceId + ", 错误信息: " + errorMessage);
        } catch (Exception e) {
            System.err.println("发送飞书告警异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 初始化飞书机器人服务
     */
    private synchronized void initFeishuBotService() {
        if (initialized) {
            return;
        }
        
        try {
            // 尝试多种方式获取Spring Bean
            feishuBotService = getFeishuBotServiceBean();
            
            if (feishuBotService != null) {
                System.out.println("FeishuBotService初始化成功");
                initialized = true;
            } else {
                System.err.println("FeishuBotService初始化失败：无法获取Bean");
            }
        } catch (Exception e) {
            System.err.println("初始化FeishuBotService时发生异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 获取FeishuBotService Bean
     */
    private FeishuBotService getFeishuBotServiceBean() {
        try {
            // 方式1：使用ApplicationContextHolder
            if (ApplicationContextHolder.getApplicationContext() != null) {
                return ApplicationContextHolder.getBean(FeishuBotService.class);
            }
        } catch (Exception e) {
            System.err.println("通过ApplicationContextHolder获取FeishuBotService失败: " + e.getMessage());
        }
        
        return null;
    }
} 