package com.kylin.common.weixin.qy.domain.common;

import lombok.Data;

/**
 * 返回对象基础类
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
@Data
public class BaseEntity {
    /** 错误码 */
    private int errcode;
    /** 错误信息 */
    private String errmsg;
}
