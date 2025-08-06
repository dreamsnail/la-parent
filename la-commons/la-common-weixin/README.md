# la-common-weixin 微信开发工具包

## 概述

la-common-weixin 是一个 Java 快速开发的微信开发工具包，提供了对微信公众号、小程序和微信支付等相关接口的封装，简化了微信开发流程。该模块支持微信小程序登录认证、消息推送、支付功能、公众号模板消息等常用功能，让开发人员能够更加便捷地集成微信能力到自己的应用中。

## 主要功能

### 1. 微信小程序

- 登录认证和会话管理
- 用户信息和手机号获取
- 小程序码生成
- 消息订阅和推送
- 云开发 TCB 功能

### 2. 微信支付

- JSAPI 支付（小程序和公众号支付）
- Native 支付（扫码支付）
- 支付查询和退款
- 支付回调处理
- 支付 V3 API 支持

### 3. 微信公众号

- 获取 Access Token
- 模板消息推送
- 素材管理
- 用户消息交互
- 公众号二维码生成

### 4. 工具类

- 微信加密数据解密
- HTTP 请求封装
- 微信签名验证
- 微信错误处理
- 通用工具方法

## 核心组件

### 1. 微信小程序模块

- **AuthorizeService**：授权登录相关接口
- **PhoneNumberService**：获取用户手机号
- **QrcodeService**：生成小程序码
- **MessageService**：消息推送相关接口
- **AccessTokenService**：获取小程序接口调用凭证
- **SecurityService**：内容安全检测
- **TcbService**：云开发功能
- **PayService**：小程序支付（V2 API）
- **PayV3Service**：小程序支付（V3 API）

### 2. 微信支付模块

- **JsApiPayService**：JSAPI 支付服务
- **NativePayService**：Native 支付服务
- **JsApiOrderParams**：JSAPI 支付参数
- **UnifiedOrderParams**：统一下单参数
- **RefundParams**：退款参数

### 3. 微信公众号模块

- **AccessTokeService**：获取公众号接口调用凭证
- **MessageService**：消息管理服务
- **QrcodeService**：生成公众号二维码
- **TemplateService**：模板消息服务
- **MaterialService**：素材管理服务

### 4. 工具类

- **WxRequest**：微信 HTTP 请求封装
- **WxUtils**：微信通用工具方法
- **HttpClientUtils**：HTTP 客户端工具
- **WechatConstants**：微信常量定义
- **crypto**：加解密工具包

## 使用示例

### 1. 微信小程序登录认证

```java
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.weixin.miniapp.api.AuthorizeApi;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Value("${wx.miniapp.appid}")
    private String appId;

    @Value("${wx.miniapp.secret}")
    private String appSecret;

    /**
     * 微信小程序登录
     */
    @PostMapping("/login")
    public ResultBean login(@RequestParam String code) {
        // 通过 code 获取用户 openid 和 session_key
        JSONObject result = AuthorizeApi.codeToSession(appId, appSecret, code);

        // 处理登录结果
        String openid = result.getString("openid");
        String sessionKey = result.getString("session_key");

        // 处理业务逻辑...

        return ResultBean.onSuccess(openid);
    }
}
```

### 2. 获取用户手机号

```java
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.weixin.miniapp.api.PhoneNumberService;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    @Autowired
    private AccessTokenService accessTokenService;

    /**
     * 获取用户手机号
     */
    @PostMapping("/phone")
    public ResultBean getPhoneNumber(@RequestParam String code) {
        // 获取接口调用凭证
        String accessToken = accessTokenService.getAccessToken();

        // 获取用户手机号
        JSONObject result = PhoneNumberService.getUserPhoneNumber(accessToken, code);

        // 解析手机号信息
        JSONObject phoneInfo = result.getJSONObject("phone_info");
        String phoneNumber = phoneInfo.getString("phoneNumber");

        return ResultBean.onSuccess(phoneNumber);
    }
}
```

### 3. 发送模板消息（公众号）

```java
import com.kylin.common.weixin.mp.api.TemplateService;
import com.kylin.common.weixin.mp.domain.template.Template;

@Service
public class NotificationService {

    @Autowired
    private AccessTokeService accessTokeService;

    /**
     * 发送订单支付成功通知
     */
    public void sendPaymentSuccessNotification(String openid, String orderId, String amount) {
        // 获取接口调用凭证
        String accessToken = accessTokeService.getAccessToken(appid, appSecret).getString("access_token");

        // 构建模板消息
        Template template = new Template();
        template.setTouser(openid);
        template.setTemplate_id("your-template-id");
        template.setUrl("https://your-website.com/order/" + orderId);

        // 设置模板数据
        JSONObject data = new JSONObject();

        // 订单编号
        JSONObject order = new JSONObject();
        order.put("value", orderId);
        order.put("color", "#173177");
        data.put("order", order);

        // 支付金额
        JSONObject amountData = new JSONObject();
        amountData.put("value", amount);
        amountData.put("color", "#173177");
        data.put("amount", amountData);

        template.setData(data);

        // 发送模板消息
        TemplateService.send(template, accessToken);
    }
}
```

### 4. 微信支付（V3 API）

```java
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.weixin.miniapp.api.PayV3Service;
import com.kylin.common.weixin.miniapp.domain.JsApiOrderParams;

@Service
public class PaymentService {

    @Value("${wx.pay.appid}")
    private String appid;

    @Value("${wx.pay.mchid}")
    private String mchid;

    /**
     * 创建支付订单
     */
    public JSONObject createPayment(String openid, String orderId, Long amount, String description) {
        // 构建支付参数
        JsApiOrderParams params = new JsApiOrderParams();
        params.setAppid(appid);
        params.setMchid(mchid);
        params.setOutTradeNo(orderId);
        params.setDescription(description);
        params.setNotifyUrl("https://your-server.com/api/pay/callback");
        params.setAmount(amount);
        params.setOpenid(openid);

        // 构建认证信息（实际项目中应该通过签名工具生成）
        String authorization = "WECHATPAY2-SHA256-RSA2048 ...";

        // 调用统一下单接口
        return PayV3Service.unifiedOrder(params, authorization);
    }
}
```

### 5. 微信数据解密

```java
import com.kylin.common.weixin.common.util.WxUtils;

@Service
public class UserService {

    @Value("${wx.miniapp.appid}")
    private String appId;

    /**
     * 解密微信数据
     */
    public JSONObject decryptWxData(String encryptedData, String sessionKey, String iv) {
        // 解密数据
        String decryptedData = WxUtils.decrypt(appId, encryptedData, sessionKey, iv);

        // 解析为 JSON
        return JSONObject.parseObject(decryptedData);
    }
}
```

## 配置说明

### 1. 依赖引入

在 pom.xml 中引入依赖：

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-common-weixin</artifactId>
</dependency>
```

### 2. 小程序配置

在 application.yml 中配置小程序参数：

```yaml
wx:
  miniapp:
    appid: your-miniapp-appid
    secret: your-miniapp-secret
    token: your-token
    aesKey: your-encoding-aes-key
    msgDataFormat: JSON
```

### 3. 微信支付配置

在 application.yml 中配置微信支付参数：

```yaml
wx:
  pay:
    appid: your-appid
    mchid: your-merchant-id
    apiKey: your-api-key
    certPath: classpath:/cert/apiclient_cert.p12
    notifyUrl: https://your-server.com/api/pay/callback
```

### 4. 公众号配置

在 application.yml 中配置公众号参数：

```yaml
wx:
  mp:
    appid: your-mp-appid
    secret: your-mp-secret
    token: your-token
    aesKey: your-encoding-aes-key
```

## 常见问题

### 1. 签名验证失败

检查以下几点：

- appId、secret 等配置是否正确
- 请求时间戳是否在有效期内（5 分钟）
- 签名算法是否正确实现

### 2. 获取 Access Token 失败

微信 Access Token 有调用频率限制，建议：

- 在应用中缓存 Access Token
- 使用定时任务定期刷新
- 设置合理的重试机制

### 3. 支付回调处理

微信支付回调需要注意：

- 验证签名确保回调的真实性
- 检查支付金额和订单状态
- 回调接口需要返回成功响应，避免微信重复回调

## 注意事项

1. 微信接口调用有频率限制，请合理管理 Access Token
2. 敏感数据（如用户信息）应当进行加密存储
3. 微信支付相关的密钥和证书需要妥善保管
4. 对接口的异常情况进行处理，提高系统健壮性
5. 定期关注微信官方文档的更新，及时调整接口调用方式

## 扩展建议

1. 可以增加微信开放平台相关功能，如 OAuth2.0 授权、第三方平台等
2. 可以扩展企业微信相关功能
3. 可以添加更多的统计和分析功能
4. 可以集成微信支付分和微信刷脸支付等新特性
