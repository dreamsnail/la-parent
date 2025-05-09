package com.kylin.common.message.sender;

/**
 * 消息发送服务
 * @author wuhao
 * @version 1.0 - 2025/1/6
 */
public interface MessageSender {
    void sendMessage(Message message);
}
