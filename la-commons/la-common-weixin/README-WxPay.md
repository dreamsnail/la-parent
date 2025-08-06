# 微信支付集成说明

## 功能说明

本模块提供微信支付相关功能，包括 JSAPI 支付和退款功能。通过配置可以控制是否启用微信支付。

## 配置说明

在应用的配置文件（如 application.yml）中添加以下配置：

```yaml
# 微信相关配置
la:
  weixin:
    # 是否开启微信支付功能
    enable-pay: false # 设置为true启用微信支付
    # 微信支付配置
    wx-pay:
      # 商户号
      mchid: 1230000109
      # 私钥证书路径
      private-key-path: cert/apiclient_key.pem
      # 证书序列号
      merchant-serial-number: 1D92CC2345DC08D9AC531D47CC9B8C6FC4111134
      # API V3密钥
      api-v3key: abcdefghijklmnopqrstuvwxyz123456
      # 应用ID
      appid: wx8888888888888888
      # 支付通知回调地址
      notify-url: https://example.com/api/pay/notify
```

## 使用说明

1. 将`la.weixin.enable-pay`设置为`true`以启用微信支付功能
2. 配置相关的微信支付参数
3. 微信支付相关的服务（PayConfigService、JsApiPayService、RefundPayService）会自动启用

## 相关服务

- `PayConfigService`: 微信支付配置服务
- `JsApiPayService`: JSAPI 支付服务
- `RefundPayService`: 退款服务

## 示例

```java
@RestController
@RequestMapping("/api/pay")
public class PayController {

    @Autowired
    private JsApiPayService jsApiPayService;

    @GetMapping("/create")
    public R<PrepayWithRequestPaymentResponse> createOrder(@RequestParam String openid,
                                                           @RequestParam Integer amount,
                                                           @RequestParam String orderNo,
                                                           @RequestParam String productName) {
        PrepayWithRequestPaymentResponse response = jsApiPayService.prepay(
            amount, productName, orderNo, openid, false);
        return R.ok(response);
    }
}
```

## 证书准备

微信支付需要使用证书，请按照以下步骤准备：

1. 登录[微信商户平台](https://pay.weixin.qq.com/)
2. 下载 API 证书
3. 将证书放置在应用指定的目录（配置中的`private-key-path`路径）

## 注意事项

- 启用微信支付功能需要设置`la.weixin.enable-pay=true`
- 确保证书路径配置正确
- 回调地址需要可以被微信服务器访问，如果是本地测试需要使用内网穿透工具
