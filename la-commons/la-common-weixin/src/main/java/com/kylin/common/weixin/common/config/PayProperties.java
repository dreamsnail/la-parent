package com.kylin.common.weixin.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信支付相关配置
 * 
 * @author wuhao
 * @version 1.0 - 2024/12/27
 */
@Data
@Component
@ConfigurationProperties(prefix = "la.weixin.pay")
public class PayProperties {

  /** 是否开启微信支付功能 */
  private boolean enable = false;

  /** 商户号 */
  private String mchid;
  /** 私钥证书路径 */
  private String privateKeyPath;
  /** 证书序列号 */
  private String merchantSerialNumber;
  /** API V3密钥 */
  private String apiV3key;
  /** 支付成功回调地址 */
  private String notifyUrl;
  /**
  * 退款成功回调地址
   */
  private String refundNotifyUrl;

  /** 公钥证书路径 */
  private String pubKeyPath;
  /** 公钥ID */
  private String pubKeyId;

  /** 是否开启商家转账功能 */
  private boolean  transferEnable = false;
  /** 转账成功回调地址 */
  private String transferNotifyUrl;
}