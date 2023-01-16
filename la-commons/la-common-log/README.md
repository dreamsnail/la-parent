
# 操作日志模块
这是一个系统操作日志模块，可以记录用户的操作日志，用于安全审计

## 使用说明

1、 接入的模块需要实现一个AsyncLogService接口，实现saveSysLog方法，里面用于可以做写日志的处理，比如写入数据库或者kafka

2、 在需要记录的日志的controller的方法上加入注解 @Log

参数说明：
* title： 一般是系统模块
* businessType： 业务类型，BusinessType中选择
* operatorType： 操作人级别， OperatorType中维护
* isSaveRequestData： 是否保持请求的参数