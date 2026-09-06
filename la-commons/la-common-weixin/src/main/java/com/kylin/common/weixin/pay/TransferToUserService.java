package com.kylin.common.weixin.pay;

import com.google.gson.annotations.SerializedName;
// 引用微信支付工具库，参考：https://pay.weixin.qq.com/doc/v3/merchant/4014931831
import com.kylin.common.weixin.common.config.PayProperties;
import com.kylin.common.weixin.common.util.WXPayUtility;
import com.wechat.pay.java.service.transferbatch.TransferBatchService;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;

/**
 * 商家转账服务
 */
@Service
@ConditionalOnProperty(prefix = "la.weixin.pay", name = "transfer-enable", havingValue = "true")
public class TransferToUserService {

    @Autowired
    private PayProperties payProperties;

    private static String HOST = "https://api.mch.weixin.qq.com";
    private static String METHOD = "POST";
    private static String PATH = "/v3/fund-app/mch-transfer/transfer-bills";

    // 将构造函数参数改为实例字段
    private String mchid;
    private String certificateSerialNo;
    private PrivateKey privateKey;
    private String wechatPayPublicKeyId;
    private PublicKey wechatPayPublicKey;

    @PostConstruct
    public void initialize() {
        try {
            // TODO: 请准备商户开发必要参数，参考：https://pay.weixin.qq.com/doc/v3/merchant/4013070756
            this.mchid = payProperties.getMchid(); // 商户号，是由微信支付系统生成并分配给每个商户的唯一标识符，商户号获取方式参考
                                                   // https://pay.weixin.qq.com/doc/v3/merchant/4013070756
            this.certificateSerialNo = payProperties.getMerchantSerialNumber(); // 商户API证书序列号，如何获取请参考
                                                                                // https://pay.weixin.qq.com/doc/v3/merchant/4013053053

            // 检查私钥路径配置
            String privateKeyPath = payProperties.getPrivateKeyPath();
            if (StringUtils.isBlank(privateKeyPath)) {
                throw new IllegalArgumentException("微信支付私钥证书路径未配置 (la.weixin.pay.private-key-path)");
            }
            this.privateKey = WXPayUtility.loadPrivateKeyFromPath(privateKeyPath); // 商户API证书私钥文件路径，本地文件路径

            this.wechatPayPublicKeyId = payProperties.getPubKeyId(); // 微信支付公钥ID，如何获取请参考
                                                                     // https://pay.weixin.qq.com/doc/v3/merchant/4013038816

            // 检查公钥路径配置
            String pubKeyPath = payProperties.getPubKeyPath();
            if (StringUtils.isBlank(pubKeyPath)) {
                throw new IllegalArgumentException("微信支付公钥证书路径未配置 (la.weixin.pay.pub-key-path)");
            }
            this.wechatPayPublicKey = WXPayUtility.loadPublicKeyFromPath(pubKeyPath); // 微信支付公钥文件路径，本地文件路径
        } catch (Exception e) {
            throw new IllegalStateException("初始化微信转账服务失败: " + e.getMessage() +
                    ". 请检查微信支付配置是否正确，包括证书文件路径和格式。", e);
        }
    }

    public TransferToUserResponse sendTransfer(TransferToUserRequest request) {
        if (StringUtils.isNotBlank(request.userName)) {
            request.userName = encrypt(request.userName);
        }
        if (StringUtils.isBlank(request.notifyUrl)) {
            request.notifyUrl = payProperties.getTransferNotifyUrl();
        }
        TransferToUserResponse response = run(request);

        return response;
    }

    public TransferToUserResponse run(TransferToUserRequest request) {
        String uri = PATH;
        String reqBody = WXPayUtility.toJson(request);

        Request.Builder reqBuilder = new Request.Builder().url(HOST + uri);
        reqBuilder.addHeader("Accept", "application/json");
        reqBuilder.addHeader("Wechatpay-Serial", wechatPayPublicKeyId);
        reqBuilder.addHeader("Authorization",
                WXPayUtility.buildAuthorization(mchid, certificateSerialNo, privateKey, METHOD, uri, reqBody));
        reqBuilder.addHeader("Content-Type", "application/json");
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), reqBody);
        reqBuilder.method(METHOD, requestBody);
        Request httpRequest = reqBuilder.build();

        // 发送HTTP请求
        OkHttpClient client = new OkHttpClient.Builder().build();
        try (Response httpResponse = client.newCall(httpRequest).execute()) {
            String respBody = WXPayUtility.extractBody(httpResponse);
            if (httpResponse.code() >= 200 && httpResponse.code() < 300) {
                // 2XX 成功，验证应答签名
                WXPayUtility.validateResponse(this.wechatPayPublicKeyId, this.wechatPayPublicKey,
                        httpResponse.headers(), respBody);

                // 从HTTP应答报文构建返回数据
                return WXPayUtility.fromJson(respBody, TransferToUserResponse.class);
            } else {
                throw new WXPayUtility.ApiException(httpResponse.code(), respBody, httpResponse.headers());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Sending request to " + uri + " failed.", e);
        }
    }

    public String encrypt(String plainText) {
        return WXPayUtility.encrypt(this.wechatPayPublicKey, plainText);
    }

    public static class TransferToUserResponse {
        @SerializedName("out_bill_no")
        public String outBillNo;

        @SerializedName("transfer_bill_no")
        public String transferBillNo;

        @SerializedName("create_time")
        public String createTime;

        @SerializedName("state")
        public TransferBillStatus state;

        @SerializedName("package_info")
        public String packageInfo;
    }

    public enum TransferBillStatus {
        @SerializedName("ACCEPTED")
        ACCEPTED,
        @SerializedName("PROCESSING")
        PROCESSING,
        @SerializedName("WAIT_USER_CONFIRM")
        WAIT_USER_CONFIRM,
        @SerializedName("TRANSFERING")
        TRANSFERING,
        @SerializedName("SUCCESS")
        SUCCESS,
        @SerializedName("FAIL")
        FAIL,
        @SerializedName("CANCELING")
        CANCELING,
        @SerializedName("CANCELLED")
        CANCELLED
    }

    public static class TransferSceneReportInfo {
        @SerializedName("info_type")
        public String infoType;

        @SerializedName("info_content")
        public String infoContent;
    }

    public static class TransferToUserRequest {
        @SerializedName("appid")
        public String appid;

        @SerializedName("out_bill_no")
        public String outBillNo;

        @SerializedName("transfer_scene_id")
        public String transferSceneId;

        @SerializedName("openid")
        public String openid;

        @SerializedName("user_name")
        public String userName;

        @SerializedName("transfer_amount")
        public Long transferAmount;

        @SerializedName("transfer_remark")
        public String transferRemark;

        @SerializedName("notify_url")
        public String notifyUrl;

        @SerializedName("user_recv_perception")
        public String userRecvPerception;

        @SerializedName("transfer_scene_report_infos")
        public List<TransferSceneReportInfo> transferSceneReportInfos;
    }

    public static class TransferToUserCallback {
        @SerializedName("out_bill_no")
        public String outBillNo;
        @SerializedName("transfer_bill_no")
        public String transferBillNo;
        @SerializedName("state")
        public TransferBillStatus state;
        @SerializedName("mch_id")
        public String mchId;
        @SerializedName("transfer_amount")
        public Long transferAmount;
        @SerializedName("openid")
        public String openid;
        @SerializedName("fail_reason")
        public String failReason;
        @SerializedName("create_time")
        public String createTime;
        @SerializedName("update_time")
        public String updateTime;
    }

}
