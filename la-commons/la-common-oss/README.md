## 配置

在 application.yml 中配置 OSS 服务器信息：

### 本地存储配置

```yml
la:
  oss:
    type: LOCAL
    local:
      path: /upload
      domain: http://localhost:8080
```

### 阿里云 OSS 配置

```yml
la:
  oss:
    type: ALIYUN
    aliyun:
      access-key-id: your-access-key-id
      access-key-secret: your-access-key-secret
      endpoint: oss-cn-beijing.aliyuncs.com
      bucket-name: your-bucket-name
      domain: https://your-custom-domain.com # 可选，自定义域名
```

## 使用示例

### 1. 后端上传文件（传统方式）

```java
@Service
public class YourBusinessService {

    @Autowired
    private OssService ossService;

    @Autowired
    private DatePathStrategy datePathStrategy;

    public String uploadAdImage(MultipartFile file) {
        // 上传广告图片，会生成类似 ad/2025/06/08/xxx.jpg 的路径
        return ossService.upload(file, FileType.AD, datePathStrategy);
    }

    public String uploadArticleImage(MultipartFile file) {
        // 上传文章图片，会生成类似 article/2025/06/08/xxx.jpg 的路径
        return ossService.upload(file, FileType.ARTICLE, datePathStrategy);
    }

    public String uploadAvatar(MultipartFile file) {
        // 上传用户头像，会生成类似 avatar/2025/06/08/xxx.jpg 的路径
        return ossService.upload(file, FileType.AVATAR, datePathStrategy);
    }

    // 如果需要自定义路径策略，可以实现 PathStrategy 接口
    public String uploadWithCustomPath(MultipartFile file, FileType fileType) {
        PathStrategy customStrategy = new PathStrategy() {
            @Override
            public String generatePath(String fileName, FileType type) {
                // 自定义路径生成逻辑
                return type.getPath() + "/custom/" + fileName;
            }
        };
        return ossService.upload(file, fileType, customStrategy);
    }
}
```

### 2. 前端直传（推荐，节省后端流量）

#### 检查是否支持前端直传

```java
@Autowired
private OssService ossService;

// 检查当前存储类型是否支持前端直传
boolean supportDirectUpload = ossService.supportDirectUpload();
```

#### 在业务代码中使用

```java
@Service
public class FileUploadService {

    @Autowired
    private OssService ossService;

    public Map<String, Object> getUploadCredentials(String fileTypeStr) {
        FileType fileType = FileType.getByPath(fileTypeStr);
        return ossService.getDirectUploadPolicy(fileType);
    }
}
```

#### 获取上传凭证

```bash
# 获取头像上传凭证
GET /api/oss/direct-upload-policy/avatar

# 带参数获取上传凭证
GET /api/oss/direct-upload-policy?fileType=article&maxFileSize=5242880&expireTime=1800000
```

#### 前端 Vue 使用示例

```javascript
// 1. 获取上传凭证
async getUploadPolicy() {
  const response = await fetch('/api/oss/direct-upload-policy/avatar');
  const result = await response.json();

  if (result.code === 200) {
    return result.data;
  } else {
    throw new Error(result.message);
  }
}

// 2. 直传文件到阿里云OSS
async uploadFile(file) {
  try {
    // 获取上传凭证
    const policy = await this.getUploadPolicy();

    // 生成唯一文件名
    const fileName = Date.now() + '_' + file.name;
    const key = policy.dir + fileName;

    // 构建FormData
    const formData = new FormData();
    formData.append('key', key);
    formData.append('policy', policy.policy);
    formData.append('OSSAccessKeyId', policy.accessid);
    formData.append('signature', policy.signature);
    formData.append('file', file);

    // 直传到OSS
    const uploadResponse = await fetch(policy.host, {
      method: 'POST',
      body: formData
    });

    if (uploadResponse.ok) {
      // 上传成功，返回文件访问URL
      return policy.host + '/' + key;
    } else {
      throw new Error('上传失败');
    }
  } catch (error) {
    console.error('上传文件失败:', error);
    throw error;
  }
}
```

### 3. 文件类型说明

- `ad`: 广告图片
- `article`: 文章图片
- `avatar`: 用户头像
- `other`: 其他类型文件

### 4. 架构扩展性

#### 支持的存储类型

- ✅ **本地存储 (LOCAL)** - 已实现
- ✅ **阿里云 OSS (ALIYUN)** - 已实现，支持前端直传
- ✅ **腾讯云 COS (TENCENT)** - 已实现，支持前端直传
- ✅ **华为云 OBS (HUAWEI)** - 已实现，支持前端直传
- 🚧 **七牛云 (QINIU)** - 框架已准备，待实现
- 🚧 **京东云 OSS (JDCLOUD)** - 框架已准备，待实现

#### 如何扩展新的存储提供商

1. **实现 BaseHandle 接口**

```java
@Component("newProviderHandle")
public class NewProviderHandle implements BaseHandle {

    @Override
    public boolean supportDirectUpload() {
        return true; // 如果支持前端直传
    }

    @Override
    public Map<String, String> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime) {
        // 实现前端直传Policy生成逻辑
        return policyMap;
    }

    // 实现其他必要方法...
}
```

2. **在 OssProperties.Type 枚举中添加新类型**

```java
public enum Type {
    LOCAL, ALIYUN, TENCENT, NEW_PROVIDER;
}
```

3. **在 OssProperties 中添加配置类**

```java
@Data
public static class NewProvider {
    private String accessKey;
    private String secretKey;
    // 其他配置...
}
```

4. **更新 spring.factories**

```
com.kylin.common.oss.handle.impl.NewProviderHandle,\
```

这样设计的好处：

- 🔄 **统一接口** - 所有存储提供商使用相同的接口
- 🎯 **易于扩展** - 新增存储提供商只需实现 BaseHandle 接口
- 🔧 **配置驱动** - 通过配置文件切换存储类型
- 🚀 **前端直传** - 支持检测和实现前端直传功能
