package com.kylin.common.log.domain;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.util.Date;

/**
 * 操作日志对象
 * @author wuhao
 * @version 1.0 - 2021/12/11
 */
@Data
public class OperLog {

    /** 日志主键 */
    private Long id;

    /** 操作模块 */
    private String title;

    /** 业务类型（0其它 1新增 2修改 3删除） */
    private Integer businessType;

    /** 业务类型数组 */
    private Integer[] businessTypes;

    /** 请求方法 */
    private String method;

    /** 请求方式 */
    private String requestMethod;

    /** 操作类别（0其它 1后台用户 2手机端用户） */
    private Integer operatorType;

    /** 操作人员 */
    private String operName;

    /** 部门名称 */
    private String deptName;

    /** 请求url */
    private String operUrl;

    /** 操作地址 */
    private String operIp;

    /** 请求参数 */
    private String operParam;

    /** 返回参数 */
    private String jsonResult;

    /** 操作状态（0正常 1异常） */
    private int operStatus;

    /** 错误消息 */
    private String errorMsg;

    /** 操作时间 */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operTime;

    /** 链路追踪ID */
    private String traceId;
}
