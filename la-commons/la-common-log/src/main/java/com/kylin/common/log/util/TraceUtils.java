package com.kylin.common.log.util;

import org.slf4j.MDC;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 链路追踪工具类
 * 使用MDC（Mapped Diagnostic Context）实现请求链路追踪
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
public class TraceUtils {
    
    /**
     * 链路追踪ID的MDC键名
     */
    public static final String TRACE_ID_KEY = "traceId";
    
    /**
     * 序号计数器，用于生成递增的序号
     */
    private static final AtomicLong SEQUENCE = new AtomicLong(1);
    
    /**
     * 本机IP地址缓存
     */
    private static volatile String LOCAL_IP;
    
    /**
     * 应用名称缓存
     */
    private static volatile String APPLICATION_NAME;
    
    /**
     * 开始链路追踪，生成新的traceId
     * 
     * @return 生成的traceId
     */
    public static String startTrace() {
        String traceId = generateTraceId();
        MDC.put(TRACE_ID_KEY, traceId);
        return traceId;
    }
    
    /**
     * 开始链路追踪，使用指定的traceId
     * 
     * @param traceId 指定的链路追踪ID
     */
    public static void startTrace(String traceId) {
        if (traceId != null && !traceId.trim().isEmpty()) {
            MDC.put(TRACE_ID_KEY, traceId);
        } else {
            startTrace();
        }
    }
    
    /**
     * 获取当前链路追踪ID
     * 
     * @return 当前的traceId，如果不存在则返回null
     */
    public static String getCurrentTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }
    
    /**
     * 结束链路追踪，清理MDC中的traceId
     */
    public static void endTrace() {
        MDC.remove(TRACE_ID_KEY);
    }
    
    /**
     * 清理所有MDC内容
     */
    public static void clearTrace() {
        MDC.clear();
    }
    
    /**
     * 生成唯一的链路追踪ID
     * 格式：[IP地址(应用名称)^时间戳^序号]
     * 例如：[10.104.18.196(yanxuan-pop-midea)^1750836189198^4]
     * 
     * @return 生成的traceId
     */
    private static String generateTraceId() {
        String ip = getLocalIpAddress();
        String appName = getApplicationName();
        long timestamp = System.currentTimeMillis();
        long sequence = SEQUENCE.getAndIncrement();
        
        return String.format("%s(%s)^%d^%d", ip, appName, timestamp, sequence);
    }
    
    /**
     * 获取本机IP地址
     * 
     * @return IP地址
     */
    private static String getLocalIpAddress() {
        if (LOCAL_IP == null) {
            synchronized (TraceUtils.class) {
                if (LOCAL_IP == null) {
                    try {
                        InetAddress inetAddress = InetAddress.getLocalHost();
                        LOCAL_IP = inetAddress.getHostAddress();
                    } catch (UnknownHostException e) {
                        LOCAL_IP = "unknown";
                    }
                }
            }
        }
        return LOCAL_IP;
    }
    
    /**
     * 获取应用名称
     * 
     * @return 应用名称
     */
    private static String getApplicationName() {
        if (APPLICATION_NAME == null) {
            synchronized (TraceUtils.class) {
                if (APPLICATION_NAME == null) {
                    // 尝试从系统属性获取应用名称
                    APPLICATION_NAME = System.getProperty("spring.application.name");
                    if (APPLICATION_NAME == null || APPLICATION_NAME.trim().isEmpty()) {
                        // 如果没有配置，使用默认名称
                        APPLICATION_NAME = "unknown-app";
                    }
                }
            }
        }
        return APPLICATION_NAME;
    }
    
    /**
     * 设置应用名称（可选，用于手动设置）
     * 
     * @param applicationName 应用名称
     */
    public static void setApplicationName(String applicationName) {
        APPLICATION_NAME = applicationName;
    }
    
    /**
     * 检查是否已经开始了链路追踪
     * 
     * @return true如果已经开始，false如果没有
     */
    public static boolean hasTrace() {
        return getCurrentTraceId() != null;
    }
} 