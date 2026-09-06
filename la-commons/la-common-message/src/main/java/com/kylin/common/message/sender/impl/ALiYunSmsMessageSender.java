package com.kylin.common.message.sender.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.kylin.common.message.properties.AliyunSmsProperties;
import com.kylin.common.message.sender.Message;
import com.kylin.common.message.sender.MessageSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 阿里云短信发送服务。
 * 4.0：补上显式 bean 名（跟 emailMessageSender/smsMessageSender 统一风格），
 * 按渠道注入的时候用 @Qualifier("aliyunSmsMessageSender") 精确指定。
 */
@Slf4j
@Component("aliyunSmsMessageSender")
public class ALiYunSmsMessageSender implements MessageSender {

    @Autowired
    private AliyunSmsProperties aliyunSmsProperties;

    private Client client;

    /**
     * 初始化阿里云短信客户端
     * @return Client
     * @throws Exception
     */
    private Client createClient() throws Exception {
        if (client == null) {
            Config config = new Config()
                    .setAccessKeyId(aliyunSmsProperties.getAccessKeyId())
                    .setAccessKeySecret(aliyunSmsProperties.getAccessKeySecret());
            config.endpoint = aliyunSmsProperties.getEndpoint();
            client = new Client(config);
        }
        return client;
    }

    /**
     * 发送短信
     * @param message 消息对象
     *                - to: 手机号码，支持对多个手机号码发送短信，手机号码之间以英文逗号（,）分隔
     *                - content: 短信模板变量对应的实际值，JSON格式。例如：{"code":"1234"}
     */
    @Override
    public void sendMessage(Message message) {
        try {
            Client client = createClient();

            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(message.getTo())
                    .setSignName(aliyunSmsProperties.getSignName())
                    .setTemplateCode(aliyunSmsProperties.getTemplateCode())
                    .setTemplateParam(message.getContent());

            SendSmsResponse response = client.sendSms(sendSmsRequest);

            if ("OK".equals(response.getBody().getCode())) {
                log.info("阿里云短信发送成功，手机号：{}，RequestId：{}", message.getTo(), response.getBody().getRequestId());
            } else {
                log.error("阿里云短信发送失败，手机号：{}，错误码：{}，错误信息：{}",
                        message.getTo(), response.getBody().getCode(), response.getBody().getMessage());
                throw new RuntimeException("短信发送失败：" + response.getBody().getMessage());
            }

        } catch (Exception e) {
            log.error("阿里云短信发送异常，手机号：{}", message.getTo(), e);
            throw new RuntimeException("短信发送异常：" + e.getMessage(), e);
        }
    }

    /**
     * 发送其他模板短信
     * @param message
     */
    public void sendMessage(Message message,String templateCode) {
        try {
            Client client = createClient();

            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(message.getTo())
                    .setSignName(aliyunSmsProperties.getSignName())
                    .setTemplateCode(templateCode)
                    .setTemplateParam(message.getContent());

            SendSmsResponse response = client.sendSms(sendSmsRequest);

            if ("OK".equals(response.getBody().getCode())) {
                log.info("阿里云短信发送成功，手机号：{}，RequestId：{}", message.getTo(), response.getBody().getRequestId());
            } else {
                log.error("阿里云短信发送失败，手机号：{}，错误码：{}，错误信息：{}",
                        message.getTo(), response.getBody().getCode(), response.getBody().getMessage());
                throw new RuntimeException("短信发送失败：" + response.getBody().getMessage());
            }

        } catch (Exception e) {
            log.error("阿里云短信发送异常，手机号：{}", message.getTo(), e);
            throw new RuntimeException("短信发送异常：" + e.getMessage(), e);
        }
    }

    /**
     * 发送验证码短信
     * @param phoneNumber 手机号码
     */
    public void sendVerificationCode(String phoneNumber, String content) {
        Message message = new Message();
        message.setTo(phoneNumber);
        message.setContent(content);
        sendMessage(message);
    }


    /**
     * 发送模板消息
     * @param phoneNumber 手机号码
     * @param templateCode 模板code
     */
    public void sendTemplateSms(String phoneNumber, String content,String templateCode) {
        Message message = new Message();
        message.setTo(phoneNumber);
        message.setContent(content);
        sendMessage(message,templateCode);
    }





}
