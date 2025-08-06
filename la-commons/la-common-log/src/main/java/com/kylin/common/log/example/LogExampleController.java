package com.kylin.common.log.example;

import com.kylin.common.log.annotation.Log;
import com.kylin.common.log.enums.BusinessType;
import com.kylin.common.log.service.FeishuBotService;
import com.kylin.common.log.util.TraceUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 日志功能使用示例
 * 
 * @author wuhao
 * @version 1.0 - 2024-01-01
 */
@RestController
@RequestMapping("/api/log/example")
public class LogExampleController {
    
    private static final Logger logger = LoggerFactory.getLogger(LogExampleController.class);
    
    @Autowired
    private FeishuBotService feishuBotService;
    
    /**
     * 测试正常日志记录（带链路追踪）
     */
    @GetMapping("/normal")
    @Log(title = "正常操作", businessType = BusinessType.OTHER)
    public String normalOperation() {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("执行正常操作，链路ID: {}", traceId);
        
        return "操作成功，链路ID: " + traceId;
    }
    
    /**
     * 测试错误日志和飞书告警
     */
    @GetMapping("/error")
    @Log(title = "错误操作", businessType = BusinessType.OTHER)
    public String errorOperation() {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("开始执行可能出错的操作，链路ID: {}", traceId);
        
        try {
            // 模拟业务异常
            int result = 10 / 0;
            return "不应该执行到这里";
        } catch (Exception e) {
            // 这条ERROR日志会触发飞书告警
            logger.error("业务操作失败，链路ID: {}", traceId, e);
            throw new RuntimeException("业务操作失败", e);
        }
    }
    
    /**
     * 测试手动发送飞书消息
     */
    @PostMapping("/feishu/send")
    @Log(title = "发送飞书消息", businessType = BusinessType.OTHER)
    public String sendFeishuMessage(@RequestBody String message) {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("手动发送飞书消息，链路ID: {}, 消息: {}", traceId, message);
        
        try {
            feishuBotService.sendTextMessage("手动发送的消息：" + message + "\n链路ID：" + traceId);
            return "飞书消息发送成功";
        } catch (Exception e) {
            logger.error("发送飞书消息失败", e);
            return "飞书消息发送失败";
        }
    }
    
    /**
     * 测试链路追踪传递
     */
    @GetMapping("/trace/propagation")
    @Log(title = "链路追踪传递", businessType = BusinessType.OTHER)
    public String tracePropagation() {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("控制器中的链路ID: {}", traceId);
        
        // 调用service方法，链路ID会自动传递
        serviceMethodExample();
        
        return "链路追踪传递测试完成，链路ID: " + traceId;
    }
    
    /**
     * 示例service方法，演示链路ID的传递
     */
    private void serviceMethodExample() {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("Service方法中的链路ID: {}", traceId);
        
        // 调用其他方法
        repositoryMethodExample();
    }
    
    /**
     * 示例repository方法，演示链路ID的传递
     */
    private void repositoryMethodExample() {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("Repository方法中的链路ID: {}", traceId);
        
        // 模拟数据库操作
        try {
            Thread.sleep(100); // 模拟耗时操作
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        logger.info("数据库操作完成，链路ID: {}", traceId);
    }
    
    /**
     * 获取当前链路ID
     */
    @GetMapping("/trace/current")
    public String getCurrentTraceId() {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("获取当前链路ID: {}", traceId);
        return "当前链路ID: " + traceId;
    }
    
    /**
     * 测试新的TraceId格式
     * 格式：[IP地址(应用名称)^时间戳^序号]
     */
    @GetMapping("/trace/format")
    @Log(title = "测试TraceId格式", businessType = BusinessType.OTHER)
    public String testTraceIdFormat() {
        String traceId = TraceUtils.getCurrentTraceId();
        logger.info("新格式的TraceId: {}", traceId);
        
        return String.format("TraceId格式示例: %s%n" +
                "格式说明: [IP地址(应用名称)^时间戳^序号]%n" +
                "- IP地址: 本机IP%n" +
                "- 应用名称: spring.application.name配置值%n" +
                "- 时间戳: 当前毫秒时间戳%n" +
                "- 序号: 递增序列号", traceId);
    }
} 