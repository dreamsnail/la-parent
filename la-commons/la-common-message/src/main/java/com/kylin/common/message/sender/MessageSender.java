package com.kylin.common.message.sender;

/**
 * 消息发送服务。
 *
 * 4.0：这个接口有三个实现（emailMessageSender/smsMessageSender/aliyunSmsMessageSender），
 * 分别对应邮件/短信占位/阿里云短信三个完全不同的发送渠道，不是同一件事的可替换实现，
 * 所以故意不给任何一个标 @Primary——按渠道注入的时候用
 * @Qualifier("emailMessageSender") / @Qualifier("aliyunSmsMessageSender") 精确指定，
 * 不要直接 @Autowired MessageSender（会因为 bean 歧义报错）。
 *
 * @author wuhao
 * @version 1.0 - 2025/1/6
 */
public interface MessageSender {
    void sendMessage(Message message);
}
