package com.kylin.common.weixin.miniapp.util;


import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;

import java.security.Signature;

/**
 * V3支付签名工具
 * @author wuhao
 * @version 1.0 - 2024/12/21
 */
public class SignV3Utils {
    
    /**
     * 获取Authorization值
     * @param method 请求方法
     * @param url 请求绝对的URL
     * @param merchantId 商户号
     * @param certificateSerialNo 签名证书号
     * @param body 请求体
     * @return  
     * @author wuhao
     * @version 1.0.0 - 2024/12/21
     */
    public static String getAuthorization(String method, String url, String merchantId, String certificateSerialNo, String body, PrivateKey privateKey) throws Exception {
        String nonceStr = RandomStringUtils.randomNumeric(8);
        long timestamp = System.currentTimeMillis() / 1000;
        String message = buildMessage(method, url, timestamp, nonceStr, body);
        String signature = sign(message, privateKey);
        return "WECHATPAY2-SHA256-RSA2048 " + "mchid=\"" + merchantId + "\","
                + "nonce_str=\"" + nonceStr + "\","
                + "signature=\"" + signature + "\","
                + "timestamp=\"" + timestamp + "\","
                + "serial_no=\"" + certificateSerialNo + "\"";

    }

    /**
     * 签名
     * @param data 需要签名的数据
     * @param privateKey 私钥
     * @return  
     * @author wuhao
     * @version 1.0.0 - 2024/12/21
     */
    public static String sign(String data, PrivateKey privateKey) throws Exception {
        // 初始化Signature对象为"SHA256withRSA"
        Signature signature = Signature.getInstance("SHA256withRSA");
        // 初始化签名算法，传入私钥
        signature.initSign(privateKey);
        // 更新要签名的数据
        signature.update(data.getBytes());

        // 生成签名
        byte[] signBytes = signature.sign();
        // 将签名结果进行Base64编码
        return Base64.getEncoder().encodeToString(signBytes);
    }


    /**
     * 构建签名字符串
     * @param null
     * @return
     * @author wuhao
     * @version 1.0.0 - 2024/12/21
     */
    public static String buildMessage(String method, String url, long timestamp, String nonceStr, String body) {
        return method + "\n"
                + url + "\n"
                + timestamp + "\n"
                + nonceStr + "\n"
                + body + "\n";
    }


    /**
     * 获取私钥
     * @param strPk 私钥字符串
     * @return  
     * @author wuhao
     * @version 1.0.0 - 2024/12/21
     */
    public static PrivateKey getPKCS8PrivateKey(String strPk) throws NoSuchAlgorithmException, InvalidKeySpecException {
        String realPK = strPk.replaceAll("-----END PRIVATE KEY-----", "")
                .replaceAll("-----BEGIN PRIVATE KEY-----", "")
                .replaceAll("\n", "");

        byte[] b1 = Base64.getDecoder().decode(realPK);

        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(b1);

        KeyFactory kf = KeyFactory.getInstance("RSA");

        return kf.generatePrivate(spec);
    }
}


