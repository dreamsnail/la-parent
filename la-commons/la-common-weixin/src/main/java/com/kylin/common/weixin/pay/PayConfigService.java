package com.kylin.common.weixin.pay;

import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.kylin.common.weixin.common.config.PayProperties;
import com.wechat.pay.java.core.RSAPublicKeyConfig;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * 微信支付接口
 * 参考文档：https://github.com/wechatpay-apiv3/wechatpay-java
 *
 * @author wuhao
 * @version 1.0 - 2023/5/26
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "la.weixin.pay", name = "enable", havingValue = "true")
public class PayConfigService {

    @Autowired
    private PayProperties payProperties;

    @Getter
    private Config config;

    @PostConstruct
    public void initialize() {
        log.info("初始化微信支付配置");
        // 使用自动更新平台证书的RSA配置
//        // 一个商户号只能初始化一个配置，否则会因为重复的下载任务报错
//        RSAAutoCertificateConfig config = new RSAAutoCertificateConfig.Builder()
//                .merchantId(payProperties.getMchid())
//                .privateKeyFromPath(payProperties.getPrivateKeyPath())
//
//                .merchantSerialNumber(payProperties.getMerchantSerialNumber())
//                .apiV3Key(payProperties.getApiV3key())
//                .build();
//        this.config = config;

        Config config =
                new RSAPublicKeyConfig.Builder()
                        .merchantId(payProperties.getMchid())
                        .privateKeyFromPath(payProperties.getPrivateKeyPath())
                        .publicKeyFromPath(payProperties.getPubKeyPath())
                        .publicKeyId(payProperties.getPubKeyId())
                        .merchantSerialNumber(payProperties.getMerchantSerialNumber())
                        .apiV3Key(payProperties.getApiV3key())
                        .build();
        this.config = config;
        log.info("微信支付配置初始化完成");
    }
}
