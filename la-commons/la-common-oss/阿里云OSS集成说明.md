# OSS 模块架构重构说明

## 重构背景

原始的实现将前端直传功能写死在独立的 DirectUploadService 中，只支持阿里云 OSS，不利于后期扩展其他云存储提供商（如腾讯云 COS）。

## 重构目标

1. **统一架构** - 将前端直传功能集成到现有的 OSS 架构中
2. **易于扩展** - 支持多种云存储提供商的无缝扩展
3. **配置驱动** - 通过配置文件切换不同的存储类型
4. **保持兼容** - 保持原有 API 的兼容性

## 新增文件

### 1. 核心实现文件

- `src/main/java/com/kylin/common/oss/handle/impl/AliyunHandle.java` - 阿里云 OSS 处理器
- `src/main/java/com/kylin/common/oss/service/DirectUploadService.java` - 前端直传服务接口
- `src/main/java/com/kylin/common/oss/service/impl/DirectUploadServiceImpl.java` - 前端直传服务实现
- `src/main/java/com/kylin/common/oss/controller/OssController.java` - OSS 相关 API 控制器

### 2. 配置和示例文件

- `src/main/resources/application-oss-example.yml` - OSS 配置示例
- `frontend-upload-example.html` - 前端直传使用示例

## 使用方式

### 1. 配置阿里云 OSS

在 `application.yml` 中添加配置：

```yaml
la:
  oss:
    type: ALIYUN
    aliyun:
      access-key-id: your-access-key-id
      access-key-secret: your-access-key-secret
      endpoint: oss-cn-beijing.aliyuncs.com
      bucket-name: your-bucket-name
      domain: https://your-custom-domain.com # 可选
```

### 2. 前端直传 API

#### 获取上传凭证

```bash
GET /api/oss/direct-upload-policy/{fileType}
GET /api/oss/direct-upload-policy?fileType=avatar&maxFileSize=5242880
```

#### 响应格式

```json
{
  "code": 200,
  "message": "获取上传凭证成功",
  "data": {
    "accessid": "your-access-key-id",
    "policy": "base64-encoded-policy",
    "signature": "policy-signature",
    "dir": "avatar/",
    "host": "https://your-bucket.oss-cn-beijing.aliyuncs.com",
    "expire": "1640995200"
  }
}
```

### 3. 前端直传流程

1. 调用 API 获取上传凭证
2. 构建 FormData 包含：
   - key: 文件路径
   - policy: 上传策略
   - OSSAccessKeyId: AccessKey ID
   - signature: 签名
   - file: 文件对象
3. 直接 POST 到 OSS 地址

## 文件类型支持

- `avatar` - 用户头像
- `article` - 文章图片
- `ad` - 广告图片
- `other` - 其他类型

## 技术优势

1. **节省后端流量** - 文件直接从前端上传到 OSS，不经过后端服务器
2. **提高上传速度** - 减少了一次网络传输
3. **降低服务器负载** - 后端只需要生成上传凭证，不处理文件流
4. **安全可控** - 通过 Policy 和签名控制上传权限和文件大小

## 兼容性

- 保持了原有的后端上传方式（OssService）
- 新增的前端直传功能（DirectUploadService）
- 支持本地存储和阿里云 OSS 之间的无缝切换

## 依赖更新

在 `pom.xml` 中新增了阿里云 OSS SDK 依赖：

```xml
<dependency>
    <groupId>com.aliyun.oss</groupId>
    <artifactId>aliyun-sdk-oss</artifactId>
    <version>3.15.2</version>
</dependency>
```
