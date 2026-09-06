package com.kylin.common.message.sender.impl;

import com.kylin.common.message.sender.Message;
import com.kylin.common.message.sender.MessageSender;
import org.springframework.stereotype.Service;

/**
 * 短信发送服务的空实现（占位，实际短信发送用 ALiYunSmsMessageSender）。
 * 4.0：补上显式 bean 名，跟 emailMessageSender/aliyunSmsMessageSender 保持同样的命名方式，
 * 避免按类型注入 MessageSender 时因为 bean 名不规整、多个候选而报歧义错误。
 *
 * @author wuhao
 * @version 1.0 - 2025/1/6
 */
@Service("smsMessageSender")
public class SmsMessageSender implements MessageSender {
    @Override
    public void sendMessage(Message message) {

    }
}
