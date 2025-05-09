package com.kylin.common.message.sender;

import lombok.Data;

/**
 * 消息对象
 * @author wuhao
 * @version 1.0 - 2025/1/6
 */
@Data
public class Message {
    /** 发送给谁 */
    private String to;
    /** 来自谁 */
    private String from;
    /** 标题 */
    private String subject;
    /** 内容 */
    private String content;
}
