# 华为云 OBS 集成说明

## 概述

本模块已集成华为云对象存储服务（OBS），支持文件的上传、删除、访问 URL 生成以及前端直传功能。

## 功能特性

- ✅ **文件上传** - 支持通过后端上传文件到华为云 OBS
- ✅ **文件删除** - 支持删除 OBS 中的文件
- ✅ **URL 生成** - 支持生成文件访问 URL（支持自定义域名）
- ✅ **前端直传** - 支持生成前端直传签名，实现浏览器直传 OBS
- ✅ **路径策略** - 支持自定义文件存储路径策略
- ✅ **多文件类型** - 支持广告、文章、头像等多种文件类型分类存储

## 前置准备

### 1. 安装华为云 OBS SDK

由于华为云 OBS SDK 不在 Maven 中央仓库，需要手动下载并安装到本地 Maven 仓库。

#### 方式一：从 GitHub 下载（推荐）

1. 访问华为云 OBS Java SDK 的 GitHub 仓库：

   ```
   https://github.com/huaweicloud/huaweicloud-sdk-java-obs/releases
   ```

2. 下载最新版本的 jar 包（如：`esdk-obs-java-3.23.12.jar`）

3. 安装到本地 Maven 仓库：
   ```bash
   mvn install:install-file \
     -Dfile=esdk-obs-java-3.23.12.jar \
     -DgroupId=com.huaweicloud \
     -DartifactId=esdk-obs-java \
     -Dversion=3.23.12 \
     -Dpackaging=jar
   ```

#### 方式二：从华为云官网下载

1. 访问华为云 OBS Java SDK 下载页面：

   ```
   https://support.huaweicloud.com/sdk-java-devg-obs/obs_21_0101.html
   ```

2. 下载 SDK 压缩包并解压

3. 找到`esdk-obs-java-x.x.x.jar`文件

4. 执行上述安装命令

#### 验证安装

安装完成后，执行以下命令验证：

```bash
mvn dependency:tree -Dverbose | grep esdk-obs-java
```

如果看到华为云 OBS SDK 的依赖信息，说明安装成功。

### 2. 开通华为云 OBS 服务

1. 登录[华为云控制台](https://console.huaweicloud.com/)
2. 开通对象存储服务（OBS）
3. 创建存储桶（Bucket）

### 3. 获取访问密钥

1. 在华为云控制台，点击右上角用户名，选择"我的凭证"
2. 在左侧导航栏选择"访问密钥"
3. 点击"新增访问密钥"，下载并保存 AccessKey 和 SecretKey

### 4. 配置存储桶权限

为了支持前端直传，需要配置存储桶的 CORS 规则：

1. 进入 OBS 控制台，选择对应的存储桶
2. 点击"访问权限控制" -> "跨域资源共享(CORS)"
3. 点击"创建"，添加 CORS 规则：

```json
{
  "AllowedOrigin": ["*"],
  "AllowedMethod": ["GET", "POST", "PUT", "DELETE", "HEAD"],
  "AllowedHeader": ["*"],
  "ExposeHeader": ["ETag", "x-obs-request-id"],
  "MaxAgeSeconds": 3600
}
```

**注意**：生产环境建议将`AllowedOrigin`设置为具体的域名，而不是使用`*`。

### 5. 配置存储桶策略（可选）

如果需要公开读取文件，可以配置存储桶策略：

1. 进入 OBS 控制台，选择对应的存储桶
2. 点击"访问权限控制" -> "桶策略"
3. 添加以下策略（允许公开读取）：

```json
{
  "Statement": [
    {
      "Sid": "PublicRead",
      "Effect": "Allow",
      "Principal": "*",
      "Action": ["GetObject"],
      "Resource": ["your-bucket-name/*"]
    }
  ]
}
```

## 配置说明

### application.yml 配置

在 Spring Boot 项目的`application.yml`中添加以下配置：

```yaml
la:
  oss:
    type: HUAWEI # 指定使用华为云OBS
    huawei:
      access-key: your-access-key-id # 华为云AccessKey
      secret-key: your-secret-access-key # 华为云SecretKey
      endpoint: obs.cn-north-4.myhuaweicloud.com # OBS endpoint
      bucket-name: your-bucket-name # 存储桶名称
      domain: https://your-custom-domain.com # 可选，自定义域名
```

### 配置参数说明

| 参数        | 必填 | 说明                                       | 示例                                 |
| ----------- | ---- | ------------------------------------------ | ------------------------------------ |
| type        | 是   | 存储类型，使用华为云时设置为`HUAWEI`       | HUAWEI                               |
| access-key  | 是   | 华为云 AccessKey                           | ABCDEFGHIJKLMNOPQRST                 |
| secret-key  | 是   | 华为云 SecretKey                           | abcdefghijklmnopqrstuvwxyz1234567890 |
| endpoint    | 是   | OBS 服务地域节点                           | obs.cn-north-4.myhuaweicloud.com     |
| bucket-name | 是   | 存储桶名称                                 | my-bucket                            |
| domain      | 否   | 自定义域名，配置后将使用此域名生成文件 URL | https://cdn.example.com              |

### 华为云 OBS 地域节点（endpoint）

| 地域        | Endpoint                             |
| ----------- | ------------------------------------ |
| 华北-北京一 | obs.cn-north-1.myhuaweicloud.com     |
| 华北-北京四 | obs.cn-north-4.myhuaweicloud.com     |
| 华东-上海一 | obs.cn-east-3.myhuaweicloud.com      |
| 华东-上海二 | obs.cn-east-2.myhuaweicloud.com      |
| 华南-广州   | obs.cn-south-1.myhuaweicloud.com     |
| 西南-贵阳一 | obs.cn-southwest-2.myhuaweicloud.com |
| 亚太-香港   | obs.ap-southeast-1.myhuaweicloud.com |
| 亚太-曼谷   | obs.ap-southeast-2.myhuaweicloud.com |
| 亚太-新加坡 | obs.ap-southeast-3.myhuaweicloud.com |

更多地域节点请参考[华为云 OBS 地域和终端节点](https://developer.huaweicloud.com/endpoint?OBS)。

## 使用示例

### 1. 后端上传文件

```java
@Service
public class FileService {

    @Autowired
    private OssService ossService;

    @Autowired
    private DatePathStrategy datePathStrategy;

    /**
     * 上传用户头像
     */
    public String uploadAvatar(MultipartFile file) {
        // 上传头像，会生成类似 avatar/2025/11/07/xxx.jpg 的路径
        return ossService.upload(file, FileType.AVATAR, datePathStrategy);
    }

    /**
     * 上传文章图片
     */
    public String uploadArticleImage(MultipartFile file) {
        // 上传文章图片，会生成类似 article/2025/11/07/xxx.jpg 的路径
        return ossService.upload(file, FileType.ARTICLE, datePathStrategy);
    }

    /**
     * 删除文件
     */
    public boolean deleteFile(String filePath) {
        return ossService.delete(filePath);
    }

    /**
     * 获取文件访问URL
     */
    public String getFileUrl(String filePath) {
        return ossService.getFileUrl(filePath);
    }
}
```

### 2. 前端直传（推荐）

前端直传可以减轻服务器负担，提高上传速度。

#### 后端接口

```java
@RestController
@RequestMapping("/api/oss")
public class OssController {

    @Autowired
    private OssService ossService;

    /**
     * 获取前端直传凭证
     */
    @GetMapping("/direct-upload-policy/{fileType}")
    public Result<Map<String, Object>> getDirectUploadPolicy(
            @PathVariable String fileType,
            @RequestParam(required = false) Long maxFileSize,
            @RequestParam(required = false) Long expireTime) {

        FileType type = FileType.getByPath(fileType);
        Map<String, Object> policy = ossService.getDirectUploadPolicy(type, maxFileSize, expireTime);
        return Result.success(policy);
    }
}
```

#### 前端 Vue 示例

```javascript
// 1. 获取上传凭证
async getUploadPolicy(fileType) {
  const response = await fetch(`/api/oss/direct-upload-policy/${fileType}`);
  const result = await response.json();

  if (result.code === 200) {
    return result.data;
  } else {
    throw new Error(result.message);
  }
}

// 2. 直传文件到华为云OBS
async uploadFile(file, fileType = 'avatar') {
  try {
    // 获取上传凭证
    const policy = await this.getUploadPolicy(fileType);

    // 生成唯一文件名
    const timestamp = Date.now();
    const randomStr = Math.random().toString(36).substring(2, 8);
    const fileName = `${timestamp}_${randomStr}_${file.name}`;
    const key = policy.dir + fileName;

    // 构建FormData（注意：字段顺序和大小写很重要）
    // ⚠️ 重要：只能添加这5个字段，不能添加其他字段（如bucket、region等）
    const formData = new FormData();
    // 1. key必须在最前面（使用policy.dir + 文件名）
    formData.append('key', key);
    // 2. 然后是AccessKeyId（注意大小写，必须是AccessKeyId）
    formData.append('AccessKeyId', policy.AccessKeyId);
    // 3. policy
    formData.append('policy', policy.policy);
    // 4. signature
    formData.append('signature', policy.signature);
    // 5. file必须在最后
    formData.append('file', file);

    // ❌ 错误示例：不要添加其他字段
    // formData.append('bucket', policy.bucketName);  // ❌ 会导致 AccessDenied
    // formData.append('region', policy.regionName);  // ❌ 会导致 AccessDenied

    // 直传到OBS
    const uploadResponse = await fetch(policy.host, {
      method: 'POST',
      body: formData
    });

    if (uploadResponse.ok) {
      // 上传成功，返回文件访问URL
      const fileUrl = policy.host + '/' + key;
      console.log('文件上传成功:', fileUrl);
      return fileUrl;
    } else {
      throw new Error('上传失败');
    }
  } catch (error) {
    console.error('上传文件失败:', error);
    throw error;
  }
}

// 3. 使用示例
handleFileChange(event) {
  const file = event.target.files[0];
  if (file) {
    this.uploadFile(file, 'avatar')
      .then(url => {
        console.log('文件URL:', url);
        // 将URL保存到表单或显示预览
      })
      .catch(error => {
        console.error('上传失败:', error);
      });
  }
}
```

#### 前端 React 示例

```javascript
import React, { useState } from "react";

function FileUpload() {
  const [uploading, setUploading] = useState(false);
  const [fileUrl, setFileUrl] = useState("");

  // 获取上传凭证
  const getUploadPolicy = async (fileType) => {
    const response = await fetch(`/api/oss/direct-upload-policy/${fileType}`);
    const result = await response.json();

    if (result.code === 200) {
      return result.data;
    } else {
      throw new Error(result.message);
    }
  };

  // 上传文件
  const uploadFile = async (file, fileType = "avatar") => {
    try {
      setUploading(true);

      // 获取上传凭证
      const policy = await getUploadPolicy(fileType);

      // 生成唯一文件名
      const timestamp = Date.now();
      const randomStr = Math.random().toString(36).substring(2, 8);
      const fileName = `${timestamp}_${randomStr}_${file.name}`;
      const key = policy.dir + fileName;

      // 构建FormData（注意：字段顺序和大小写很重要）
      // ⚠️ 重要：只能添加这5个字段，不能添加其他字段（如bucket、region等）
      const formData = new FormData();
      // 1. key必须在最前面（使用policy.dir + 文件名）
      formData.append("key", key);
      // 2. 然后是AccessKeyId（注意大小写，必须是AccessKeyId）
      formData.append("AccessKeyId", policy.AccessKeyId);
      // 3. policy
      formData.append("policy", policy.policy);
      // 4. signature
      formData.append("signature", policy.signature);
      // 5. file必须在最后
      formData.append("file", file);

      // ❌ 错误示例：不要添加其他字段
      // formData.append("bucket", policy.bucketName);  // ❌ 会导致 AccessDenied
      // formData.append("region", policy.regionName);  // ❌ 会导致 AccessDenied

      // 直传到OBS
      const uploadResponse = await fetch(policy.host, {
        method: "POST",
        body: formData,
      });

      if (uploadResponse.ok) {
        const fileUrl = policy.host + "/" + key;
        setFileUrl(fileUrl);
        console.log("文件上传成功:", fileUrl);
        return fileUrl;
      } else {
        throw new Error("上传失败");
      }
    } catch (error) {
      console.error("上传文件失败:", error);
      throw error;
    } finally {
      setUploading(false);
    }
  };

  // 处理文件选择
  const handleFileChange = (event) => {
    const file = event.target.files[0];
    if (file) {
      uploadFile(file, "avatar");
    }
  };

  return (
    <div>
      <input type="file" onChange={handleFileChange} disabled={uploading} />
      {uploading && <p>上传中...</p>}
      {fileUrl && (
        <div>
          <p>上传成功！</p>
          <img src={fileUrl} alt="上传的文件" style={{ maxWidth: "300px" }} />
        </div>
      )}
    </div>
  );
}

export default FileUpload;
```

### 3. 文件类型说明

系统预定义了以下文件类型，不同类型的文件会存储在不同的目录下：

| 文件类型 | 枚举值              | 存储路径前缀 | 说明         |
| -------- | ------------------- | ------------ | ------------ |
| 广告图片 | FileType.AD         | ad/          | 广告相关图片 |
| 文章图片 | FileType.ARTICLE    | article/     | 文章内容图片 |
| 用户头像 | FileType.AVATAR     | avatar/      | 用户头像     |
| 身份证   | FileType.IDCARD     | idcard/      | 身份证照片   |
| 企业资质 | FileType.ENTERPRISE | enterprise/  | 企业资质文件 |
| 登记文件 | FileType.CHECK      | check/       | 登记相关文件 |
| 二维码   | FileType.QRCODE     | qrcode/      | 二维码图片   |
| 其他     | FileType.OTHER      | other/       | 其他类型文件 |

## 常见问题

### 1. 前端直传失败，提示"AccessDenied" 或 "Authentication Failed"

**原因**：这是最常见的问题，通常由以下原因引起：

1. **表单字段名称大小写错误**：华为云 OBS 对字段名称大小写非常敏感

   - ❌ 错误：`accessKeyId`（小写）
   - ✅ 正确：`AccessKeyId`（首字母大写）

2. **表单字段顺序错误**：华为云 OBS 要求特定的字段顺序

   - 正确顺序：`key` → `AccessKeyId` → `policy` → `signature` → `file`

3. **key 字段值不匹配**：前端传的 key 必须符合后端 policy 中的路径限制

   - 例如：policy 限制了`starts-with: avatar/`，则 key 必须以`avatar/`开头

4. **提交了额外的字段**：错误信息 `Extra input fields: xxx`
   - 华为云 OBS 的 policy 非常严格，只允许提交 policy 中声明的字段
   - ❌ 常见错误：把 `bucket`、`region`、`endpoint` 等元信息字段也添加到 FormData
   - ✅ 正确做法：**只提交 5 个字段**：`key`、`AccessKeyId`、`policy`、`signature`、`file`

**解决方案**：

```javascript
// ✅ 正确的FormData构建方式（只能有这5个字段）
const formData = new FormData();
formData.append("key", policy.dir + fileName); // 1. key在最前
formData.append("AccessKeyId", policy.AccessKeyId); // 2. 注意大写A和K和I
formData.append("policy", policy.policy); // 3. policy
formData.append("signature", policy.signature); // 4. signature
formData.append("file", file); // 5. file在最后

// ❌ 错误：不要添加其他字段
// formData.append("bucket", policy.bucketName);         // 会导致 AccessDenied
// formData.append("region", policy.regionName);         // 会导致 AccessDenied
// formData.append("endpoint", policy.endpoint);         // 会导致 AccessDenied
```

### 2. 后端上传失败，提示"Access Denied"

**原因**：AccessKey 或 SecretKey 配置错误，或者没有权限访问该存储桶。

**解决方案**：

- 检查配置文件中的 AccessKey 和 SecretKey 是否正确
- 确认该 AccessKey 有权限访问指定的存储桶
- 在华为云 IAM 中检查用户权限配置

### 3. 前端直传失败，提示 CORS 错误

**原因**：存储桶未配置 CORS 规则或配置不正确。

**解决方案**：

- 按照上文"配置存储桶权限"章节配置 CORS 规则
- 确保 CORS 规则中的`AllowedOrigin`包含前端域名
- 检查`AllowedMethod`是否包含 POST 方法

### 4. 文件上传成功但无法访问

**原因**：存储桶或文件的访问权限设置为私有。

**解决方案**：

- 方案 1：配置存储桶策略，允许公开读取（参考上文"配置存储桶策略"）
- 方案 2：使用华为云 OBS 的临时授权 URL 功能（需要额外开发）
- 方案 3：配置自定义域名，并在 CDN 层面处理访问控制

### 5. 如何使用自定义域名？

**步骤**：

1. 在华为云 OBS 控制台，进入存储桶设置
2. 点击"域名管理" -> "绑定用户域名"
3. 输入自定义域名并完成验证
4. 在 DNS 服务商处添加 CNAME 记录，指向 OBS 提供的域名
5. 在配置文件中设置`domain`参数为自定义域名

### 6. 支持哪些文件格式？

华为云 OBS 支持存储任意格式的文件，没有格式限制。但建议：

- 图片文件：jpg, png, gif, webp, svg
- 文档文件：pdf, doc, docx, xls, xlsx
- 视频文件：mp4, avi, mov
- 其他文件：根据业务需求

### 7. 文件大小限制

- 单个文件大小：默认最大 10MB（可通过`maxFileSize`参数调整）
- 华为云 OBS 单个对象最大支持：5TB
- 建议单个文件不超过 100MB，大文件建议使用分片上传

## 性能优化建议

### 1. 使用 CDN 加速

配置华为云 CDN 加速文件访问，提升用户体验：

- 在华为云 CDN 控制台创建加速域名
- 将源站设置为 OBS 存储桶
- 配置缓存规则和防盗链

### 2. 图片处理

华为云 OBS 支持图片处理功能，可以在 URL 中添加参数实现：

- 图片缩放：`?x-image-process=image/resize,w_200`
- 图片裁剪：`?x-image-process=image/crop,w_200,h_200`
- 图片格式转换：`?x-image-process=image/format,webp`

### 3. 前端直传

生产环境强烈建议使用前端直传：

- 减轻服务器带宽压力
- 提高上传速度
- 降低服务器成本

### 4. 生命周期管理

配置生命周期规则，自动删除或转储过期文件：

- 临时文件：30 天后自动删除
- 归档文件：90 天后转为归档存储
- 冷数据：180 天后转为冷存储

## 安全建议

1. **密钥安全**

   - 不要将 AccessKey 和 SecretKey 提交到代码仓库
   - 使用环境变量或配置中心管理密钥
   - 定期轮换 AccessKey

2. **访问控制**

   - 遵循最小权限原则，只授予必要的权限
   - 使用 IAM 用户而不是主账号 AccessKey
   - 配置合理的存储桶策略

3. **CORS 配置**

   - 生产环境不要使用`*`作为 AllowedOrigin
   - 只允许信任的域名访问
   - 定期审查 CORS 规则

4. **防盗链**
   - 配置 Referer 白名单
   - 使用签名 URL 限制访问时间
   - 启用华为云 CDN 的防盗链功能

## 相关文档

- [华为云 OBS 官方文档](https://support.huaweicloud.com/obs/index.html)
- [华为云 OBS Java SDK 文档](https://support.huaweicloud.com/sdk-java-devg-obs/obs_21_0001.html)
- [华为云 OBS API 参考](https://support.huaweicloud.com/api-obs/obs_04_0001.html)
- [华为云 OBS 最佳实践](https://support.huaweicloud.com/bestpractice-obs/obs_05_0000.html)

## 技术支持

如有问题，请联系：

- 项目维护者：wuhao
- 创建日期：2025-11-07
- 版本：1.0
