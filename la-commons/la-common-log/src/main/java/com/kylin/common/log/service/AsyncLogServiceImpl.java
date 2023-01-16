package com.kylin.common.log.service;

import com.kylin.common.log.domain.OperLog;
import org.springframework.scheduling.annotation.Async;

/**
 * 异步调用日志服务，系统默认实现
 *
 * @author wuhao
 * @since 2.5.0- 2021-12-21
 */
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
        System.out.println("这是一个默认实现");
    }
}
