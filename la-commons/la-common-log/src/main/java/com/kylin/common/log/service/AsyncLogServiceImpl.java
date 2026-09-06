package com.kylin.common.log.service;

import com.kylin.common.log.domain.OperLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;

/**
 * 异步调用日志服务，系统默认实现
 * 4.0：F5 —— 这是一个必须被下游覆盖的扩展点（la-common-log 本身不知道具体
 * 该往哪张表/哪个下游系统写操作日志），之前用 System.out.println 静默提示，
 * 如果下游忘了提供真实 bean，操作日志会在没有任何 warn 级别提示的情况下悄悄消失。
 *
 * @author wuhao
 * @since 2.5.0- 2021-12-21
 */
@Slf4j
public class AsyncLogServiceImpl implements AsyncLogService
{
    /**
     * 保存系统日志记录
     */
    @Async
    @Override
    public void saveSysLog(OperLog operLog)
    {
        // todo 为了解耦，可以写到一个文本文件里，然后通过filebeat去收集
        log.warn("AsyncLogService 使用的是默认空实现，操作日志不会被持久化。" +
                "请在业务模块中提供 AsyncLogService 的真实 Bean 实现（参考 la-module-system 的 AsyncLogServiceImpl）。operLog={}", operLog);
    }
}
