# 腾讯云 COS 集成说明

## 功能概述

本模块实现了完整的腾讯云 COS（对象存储服务）集成功能，包括：

- 文件上传（后端上传）
- 文件删除
- 获取文件访问 URL
- 前端直传支持（使用临时密钥）

## 依赖配置

### Maven 依赖

已在 `pom.xml` 中添加以下依赖：

```xml
<!-- 腾讯云COS SDK -->
<dependency>
    <groupId>com.qcloud</groupId>
    <artifactId>cos_api</artifactId>
    <version>5.6.155</version>
</dependency>

<!--腾讯云sts skd-->
<dependency>
    <groupId>com.tencentcloudapi</groupId>
    <artifactId>tencentcloud-sdk-java</artifactId>
    <version>3.1.440</version>
</dependency>
```

## 配置说明

### application.yml 配置

```yml
la:
  oss:
    type: TENCENT # 设置为腾讯云存储
    tencent:
      secret-id: 你的SecretId # 腾讯云访问密钥ID
      secret-key: 你的SecretKey # 腾讯云访问密钥Secret
      region: ap-guangzhou # 存储桶所在地域
      bucket-name: your-bucket-name # 存储桶名称
      app-id: 1234567890 # 腾讯云APPID
      domain: https://your-cdn.com # 可选，自定义域名（如果配置了CDN）
      duration-seconds: 1800 # 临时密钥有效期，默认30分钟
```

### 配置参数说明

| 参数             | 必需 | 说明                                    |
| ---------------- | ---- | --------------------------------------- |
| secret-id        | 是   | 腾讯云访问密钥 ID                       |
| secret-key       | 是   | 腾讯云访问密钥 Secret                   |
| region           | 是   | 存储桶所在地域，如 ap-guangzhou         |
| bucket-name      | 是   | 存储桶名称                              |
| app-id           | 是   | 腾讯云 APPID                            |
| domain           | 否   | 自定义域名，如果配置了 CDN 加速域名     |
| duration-seconds | 否   | 临时密钥有效期，默认 1800 秒（30 分钟） |

## 使用示例

### 1. 后端文件上传

```java
@Service
public class FileUploadService {

    @Autowired
    private OssService ossService;

    @Autowired
    private DatePathStrategy datePathStrategy;

    /**
     * 上传用户头像
     */
    public String uploadAvatar(MultipartFile file) {
        return ossService.upload(file, FileType.AVATAR, datePathStrategy);
    }

    /**
     * 上传文章图片
     */
    public String uploadArticleImage(MultipartFile file) {
        return ossService.upload(file, FileType.ARTICLE, datePathStrategy);
    }

    /**
     * 使用InputStream上传
     */
    public String uploadFromStream(InputStream inputStream, String fileName, FileType fileType) {
        return ossService.upload(inputStream, fileName, fileType, datePathStrategy);
    }
}
```

### 2. 删除文件

```java
@Service
public class FileService {

    @Autowired
    private OssService ossService;

    /**
     * 删除文件
     */
    public boolean deleteFile(String filePath) {
        return ossService.delete(filePath);
    }
}
```

### 3. 获取文件访问 URL

```java
@Service
public class FileService {

    @Autowired
    private OssService ossService;

    /**
     * 获取文件访问URL
     */
    public String getFileUrl(String filePath) {
        return ossService.getFileUrl(filePath);
    }
}
```

### 4. 前端直传

#### 后端接口

```java
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Autowired
    private OssService ossService;

    /**
     * 获取前端直传的临时密钥和策略
     */
    @GetMapping("/policy")
    public Map<String, Object> getUploadPolicy(
            @RequestParam FileType fileType,
            @RequestParam(required = false) Long maxFileSize,
            @RequestParam(required = false) Long expireTime) {

        return ossService.getDirectUploadPolicy(fileType, maxFileSize, expireTime);
    }
}
```

#### 前端 JavaScript 示例

```javascript
// 1. 获取上传策略
async function getUploadPolicy(fileType) {
  const response = await fetch(`/api/upload/policy?fileType=${fileType}`);
  return await response.json();
}

// 2. 使用COS JavaScript SDK进行直传
async function uploadFile(file, fileType) {
  // 获取临时密钥
  const policy = await getUploadPolicy(fileType);

  // 初始化COS SDK
  const cos = new COS({
    getAuthorization: function (options, callback) {
      callback({
        TmpSecretId: policy.tmpSecretId,
        TmpSecretKey: policy.tmpSecretKey,
        SecurityToken: policy.sessionToken,
        ExpiredTime: policy.expiredTime,
      });
    },
  });

  // 生成文件路径
  const fileName = file.name;
  const extension = fileName.substring(fileName.lastIndexOf("."));
  const key = `${fileType}/2025/01/03/${generateUUID()}${extension}`;

  // 上传文件
  return new Promise((resolve, reject) => {
    cos.putObject(
      {
        Bucket: policy.bucket,
        Region: policy.region,
        Key: key,
        Body: file,
      },
      function (err, data) {
        if (err) {
          reject(err);
        } else {
          resolve({
            key: key,
            location: data.Location,
            url: `${policy.domain}/${key}`,
          });
        }
      }
    );
  });
}
```

## 文件路径策略

系统支持多种路径生成策略：

### 1. DatePathStrategy（按日期分类）

生成路径格式：`{fileType}/{yyyy}/{MM}/{dd}/{uuid}.{extension}`

示例：`avatar/2025/01/03/abc123def456.jpg`

### 2. 自定义路径策略

```java
@Component
public class CustomPathStrategy implements PathStrategy {

    @Override
    public String generatePath(String fileName, FileType fileType) {
        // 自定义路径生成逻辑
        String extension = fileName.substring(fileName.lastIndexOf("."));
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        return fileType.getPath() + "/custom/" + uniqueId + extension;
    }
}
```

## 异常处理

### 常见异常类型

1. **CosServiceException** - COS 服务端异常

   - 检查存储桶名称、地域配置是否正确
   - 检查访问权限是否足够

2. **CosClientException** - COS 客户端异常

   - 检查网络连接
   - 检查 SecretId 和 SecretKey 是否正确

3. **RuntimeException** - 其他运行时异常
   - 检查文件流是否有效
   - 检查配置参数是否完整

### 异常处理建议

```java
@Service
public class FileService {

    @Autowired
    private OssService ossService;

    public String uploadFileWithRetry(MultipartFile file, FileType fileType) {
        int maxRetries = 3;
        int retries = 0;

        while (retries < maxRetries) {
            try {
                return ossService.upload(file, fileType, new DatePathStrategy());
            } catch (RuntimeException e) {
                retries++;
                if (retries >= maxRetries) {
                    throw new BusinessException("文件上传失败，请稍后重试", e);
                }
                // 等待后重试
                try {
                    Thread.sleep(1000 * retries);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new BusinessException("文件上传被中断", ie);
                }
            }
        }
        throw new BusinessException("文件上传失败");
    }
}
```

## 性能优化建议

1. **连接池配置**：COS 客户端支持连接池配置，可以提高并发性能
2. **分片上传**：对于大文件（>5MB），建议使用分片上传
3. **CDN 加速**：配置 CDN 域名以加速文件访问
4. **缓存策略**：对临时密钥进行合理缓存，避免频繁请求

## 注意事项

1. **安全性**：

   - 不要在前端代码中硬编码 SecretId 和 SecretKey
   - 使用临时密钥进行前端直传
   - 设置合理的权限策略

2. **存储桶配置**：

   - 确保存储桶已创建并设置正确的权限
   - 建议开启版本控制和跨域访问配置

3. **费用控制**：

   - 定期清理不需要的文件
   - 设置生命周期规则自动删除过期文件
   - 监控存储和流量使用情况

4. **地域选择**：
   - 选择距离用户较近的地域以提高访问速度
   - 考虑数据合规要求选择合适的地域
