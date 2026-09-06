package com.kylin.common.message.sender.impl;

import com.kylin.common.message.sender.Message;
import com.kylin.common.message.sender.MessageSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * 邮箱发送服务
 * @author wuhao
 * @version 1.0 - 2025/1/6
 */
@Service("emailMessageSender")
public class EmailMessageSender implements MessageSender {

    @Autowired
    private JavaMailSender javaMailSender;

//    @Value("${spring.mail.username}")
//    private String from;

    @Override
    public void sendMessage(Message message) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

//            System.out.println("========>" + from);
            helper.setFrom("419946934@qq.com");
            helper.setTo(message.getTo());
            helper.setSubject(message.getSubject());
            helper.setText(message.getContent(), true); // 第二个参数表示是否为HTML内容

            // 如果需要附件，可以这样做：
            // File file = new File("/path/to/file");
            // FileSystemResource fileResource = new FileSystemResource(file);
            // helper.addAttachment(file.getName(), fileResource);

            javaMailSender.send(mimeMessage);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
