package com.kylin.common.weixin.mp.bean.message;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.kylin.common.weixin.mp.enums.MsgType;
import lombok.Data;

/**
 * 基本消息
 * @author wuhao
 * @version 1.0 - 2023/6/5
 */
@Data
public class BaseMessage {
    private String toUserName;
    private String fromUserName;
    private long createTime;
    private MsgType msgType;
}
