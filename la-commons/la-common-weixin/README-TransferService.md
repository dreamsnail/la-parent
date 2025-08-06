# 微信转账服务使用说明

## 问题解决方案

您遇到的错误 `java.lang.IllegalArgumentException: Illegal base64 character 2d` 是由于微信支付证书配置问题导致的。

## 解决步骤

### 1. 启用微信支付功能

确保在配置文件中启用微信支付：

```yaml
la:
  weixin:
    pay:
      enable: true # 设置为 true 启用微信支付
```

### 2. 配置证书路径

按照以下格式配置微信支付参数：

```yaml
la:
  weixin:
    pay:
      enable: true
      # 商户号
      mchid: 你的商户号
      # 私钥证书路径
      private-key-path: cert/apiclient_key.pem
      # 证书序列号
      merchant-serial-number: 你的证书序列号
      # API V3密钥
      api-v3key: 你的APIv3密钥
      # 支付成功回调地址
      notify-url: https://yourdomain.com/api/pay/notify
      # 公钥证书路径
      pub-key-path: cert/wechatpay_public_key.pem
      # 公钥ID
      pub-key-id: 你的微信支付公钥ID
```

### 3. 证书文件准备

1. **下载证书**：从微信商户平台下载 API 证书
2. **文件格式**：确保证书文件是 PEM 格式
3. **文件路径**：将证书文件放在项目的 classpath 下的 `cert/` 目录中

### 4. 证书格式要求

私钥文件应该以以下格式开头和结尾：

```
-----BEGIN PRIVATE KEY-----
[私钥内容]
-----END PRIVATE KEY-----
```

公钥文件应该以以下格式开头和结尾：

```
-----BEGIN PUBLIC KEY-----
[公钥内容]
-----END PUBLIC KEY-----
```

### 5. 常见问题

- **证书路径错误**：确保证书文件存在于指定路径
- **证书格式错误**：检查证书文件是否为 PEM 格式
- **配置前缀错误**：确保使用正确的配置前缀 `la.weixin.pay`
- **服务未启用**：如果不需要使用转账功能，可以将 `enable` 设置为 `false`

## 使用示例

```java
@Autowired
private TransferToUserService transferToUserService;

public void transferMoney() {
    TransferToUserRequest request = new TransferToUserRequest();
    request.appid = "your-appid";
    request.outBillNo = "order-" + System.currentTimeMillis();
    request.transferSceneId = "1000";
    request.openid = "user-openid";
    request.transferAmount = 100L; // 金额，单位分
    request.transferRemark = "转账备注";

    TransferToUserResponse response = transferToUserService.sendTransfer(request);
    System.out.println("转账结果: " + response);
}
```

## 注意事项

1. 转账功能需要在微信商户平台开通相应权限
2. 证书文件包含敏感信息，请妥善保管
3. 生产环境中不要在配置文件中硬编码证书路径
4. 建议使用配置中心或环境变量管理敏感配置
