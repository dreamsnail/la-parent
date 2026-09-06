package com.kylin.common.weixin.pay;

import com.alibaba.fastjson2.JSON;
import com.kylin.common.weixin.common.config.PayProperties;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.wechat.pay.java.service.payments.model.Transaction;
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
public class JsApiPayService {

    @Autowired
    private PayProperties payProperties;

    @Autowired
    private PayConfigService payConfigService;

    private JsapiServiceExtension service;

    @PostConstruct
    public void initialize() {
        log.info("初始化微信支付JSAPI服务");
        service = new JsapiServiceExtension.Builder().config(payConfigService.getConfig()).build();
        log.info("微信支付JSAPI服务初始化完成");
    }

    /**
     * 预下单
     *
     * @param appid         应用ID
     * @param totalFee      支付金额
     * @param productName   产品名称
     * @param outTradeNo    订单号
     * @param openid        用户openid
     * @param profitSharing 是否分账
     * @param attach  商户数据包，可以用来处理业务场景
     * @return
     * @author wuhao
     * @version 1.0.0 - 2024/12/23
     */
    public PrepayWithRequestPaymentResponse prepay(String appid,Integer totalFee, String productName, String outTradeNo,
            String openid, boolean profitSharing, String attach) {
        long begin = System.currentTimeMillis();
        PrepayRequest request = null;
        PrepayWithRequestPaymentResponse response = null;
        try {
            // 构建service
            request = new PrepayRequest();
            Amount amount = new Amount();
            amount.setTotal(totalFee);
            request.setAmount(amount);
            request.setAppid(appid);
            request.setMchid(payProperties.getMchid());
            request.setDescription(productName);
            request.setNotifyUrl(payProperties.getNotifyUrl());
            request.setOutTradeNo(outTradeNo);
            request.setAttach(attach);
            Payer payer = new Payer();
            payer.setOpenid(openid);
            request.setPayer(payer);
            // 是否分账
            SettleInfo settleInfo = new SettleInfo();
            settleInfo.setProfitSharing(profitSharing);
            request.setSettleInfo(settleInfo);
            // 调用下单方法，得到应答
            response = service.prepayWithRequestPayment(request);
            return response;
        } finally {
            log.info("\n【微信请求接口】: {}\n【微信请求参数】：{}\n【微信响应数据】：{}\n【微信接口耗时】:{}",
                    "native下单接口", JSON.toJSONString(request), JSON.toJSONString(response),
                    (System.currentTimeMillis() - begin) + "ms");
        }
    }

    /**
     * 预下单
     *
     * @param request       下单请求参数
     * @return
     * @author wuhao
     * @version 1.0.0 - 2024/12/23
     */
    public PrepayWithRequestPaymentResponse prepay(PrepayRequest request) {
        long begin = System.currentTimeMillis();
        PrepayWithRequestPaymentResponse response = null;
        try {
            // 调用下单方法，得到应答
            response = service.prepayWithRequestPayment(request);
            return response;
        } finally {
            log.info("\n【微信请求接口】: {}\n【微信请求参数】：{}\n【微信响应数据】：{}\n【微信接口耗时】:{}",
                    "native下单接口", JSON.toJSONString(request), JSON.toJSONString(response),
                    (System.currentTimeMillis() - begin) + "ms");
        }
    }

    /**
     * 根据订单号查询订单
     * 
     * @param outTradeNo 订单号
     * @return
     * @author wuhao
     * @version 1.0.0 - 2024/12/23
     */
    public Transaction queryOrderByOutTradeNo(String outTradeNo) {
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setMchid(payProperties.getMchid());
        request.setOutTradeNo(outTradeNo);
        return service.queryOrderByOutTradeNo(request);
    }

    // /**
    // * native 下单接口
    // * @param totalFee 总金额，单位分
    // * @param productName 商品描述
    // * @param outTradeNo 商户订单编号
    // * @return 支付二维码内容，需要通过二维码工具将其写入二维码
    // * @author wuhao
    // * @version 1.0.0 - 2023/5/29
    // */
    // public String prePay(Integer totalFee, String productName, String outTradeNo)
    // {
    // long begin = System.currentTimeMillis();
    // PrepayRequest request = null;
    // PrepayResponse response = null;
    // try {
    // // 构建service
    // NativePayService service = new
    // NativePayService.Builder().config(config).build();
    // // request.setXxx(val)设置所需参数，具体参数可见Request定义
    // request = new PrepayRequest();
    // Amount amount = new Amount();
    // amount.setTotal(totalFee);
    // request.setAmount(amount);
    // request.setAppid(configProperties.getWxPay().getAppid());
    // request.setMchid(configProperties.getPaySubMchId());
    // request.setDescription(productName);
    // request.setNotifyUrl(configProperties.getWxPay().getNotifyUrl());
    // request.setOutTradeNo(outTradeNo);
    // // 调用下单方法，得到应答
    // response = service.prepay(request);
    // // 使用微信扫描 code_url 对应的二维码，即可体验Native支付
    //// System.out.println(response.getCodeUrl());
    // return response.getCodeUrl();
    // } finally {
    // log.info("\n【微信请求接口】: {}\n【微信请求参数】：{}\n【微信响应数据】：{}\n【微信接口耗时】:{}",
    // "native下单接口", JSON.toJSONString(request),
    // JSON.toJSONString(response),(System.currentTimeMillis() - begin)+"ms");
    // }
    // }
    //
    // public String genPayQrcode(String codeUrl, String productName)
    // {
    // // 转换流信息写出
    // ByteArrayOutputStream os = new ByteArrayOutputStream();
    // try
    // {
    // QrcodeWordConfig config = (QrcodeWordConfig) new QrcodeWordConfig()
    // .setBorderSize(2)
    // .setPadding(10)
    // .setMasterColor("#778899")
    // .setLogoBorderColor("#B0C4DE")
    // .setCodeEyesPointColor("#BC8F8F");
    // // .setCodeEyesFormat(QreyesFormat.DR2_BORDER_C_POINT);
    //
    // config.setMasterColor("#000000");
    // QrcodeWordGenerator qrcodeWordGenerator = new
    // QrcodeWordGenerator(config).generate( codeUrl, productName);
    // qrcodeWordGenerator.getImage();
    // ImageIO.write(qrcodeWordGenerator.getImage(), "png", os);
    //
    // File newFile = File.createTempFile("test", ".png");
    // ImageIO.write(qrcodeWordGenerator.getImage(), "PNG", newFile);
    // newFile.deleteOnExit();
    //
    // }
    // catch (IOException e)
    // {
    // throw new ServiceException("二维码生成异常，您也可以到小程序端进行支付");
    // }
    //
    // ;
    // BASE64Encoder encoder = new BASE64Encoder();
    // return encoder.encode(os.toByteArray());
    // }
    //
    // /**
    // * 回调通知
    // * @param httpServletRequest 请求
    // * @return
    // * @author wuhao
    // * @version 1.0.0 - 2023/5/26
    // */
    // public Transaction callback(HttpServletRequest httpServletRequest) throws
    // IOException {
    // String signature = httpServletRequest.getHeader("Wechatpay-Signature");
    // String nonce = httpServletRequest.getHeader("Wechatpay-Nonce");
    // String timestamp = httpServletRequest.getHeader("Wechatpay-Timestamp");
    // String serial = httpServletRequest.getHeader("Wechatpay-Serial");
    // String signatureType =
    // httpServletRequest.getHeader("Wechatpay-Signature-Type");
    //
    //// System.out.println(String.format("signature=%s,nonce=%s,timestamp=%s",
    // signature, nonce, timestamp));
    // StringBuilder body = new StringBuilder();
    // String line;
    // BufferedReader reader = httpServletRequest.getReader();
    // while ((line = reader.readLine()) != null) {
    // body.append(line);
    // }
    // String requestBody = body.toString();
    // // 构造 RequestParam
    // RequestParam requestParam = new RequestParam.Builder()
    // .serialNumber(configProperties.getWxPay().getMerchantSerialNumber())
    // .nonce(nonce)
    // .signature(signature)
    // .timestamp(timestamp)
    // .serialNumber(serial)
    // .signType(signatureType)
    // .body(requestBody)
    // .build();
    //
    // // 初始化 NotificationParser
    // NotificationParser parser = new NotificationParser((NotificationConfig)
    // config);
    //
    // // 以支付通知回调为例，验签、解密并转换成 Transaction, todo 待完善
    // Transaction transaction = parser.parse(requestParam, Transaction.class);
    // return transaction;
    // }
}
