package com.kylin.common.log.service;

import com.kylin.common.log.domain.OperLog;
import org.springframework.scheduling.annotation.Async;

/**
 * 异步调用日志服务接口
 *
 * @author wuhao
 * @version 2.5.0 - 2021-12-11
 */
public interface AsyncLogService
{
    /**
     * 保存系统日志记录
     * @param operLog 操作日志对象
     * @return
     * @author wuhao
     * @since 2.2.3 - 2021/12/11
     */
    @Async
    public void saveSysLog(OperLog operLog);
}
