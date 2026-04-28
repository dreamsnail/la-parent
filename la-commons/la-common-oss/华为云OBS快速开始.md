# 华为云OBS快速开始指南

## 概述

本文档提供华为云OBS集成的快速开始指南，帮助您快速接入华为云对象存储服务。

## 快速开始

### 步骤1：安装华为云OBS SDK

华为云OBS SDK需要手动安装到本地Maven仓库。

```bash
# 1. 下载SDK（选择以下任一方式）
# 方式A：从GitHub下载
wget https://github.com/huaweicloud/huaweicloud-sdk-java-obs/releases/download/3.23.12/esdk-obs-java-3.23.12.jar

# 方式B：从华为云官网下载
# 访问：https://support.huaweicloud.com/sdk-java-devg-obs/obs_21_0101.html

# 2. 安装到本地Maven仓库
mvn install:install-file \
  -Dfile=esdk-obs-java-3.23.12.jar \
  -DgroupId=com.huaweicloud \
  -DartifactId=esdk-obs-java \
  -Dversion=3.23.12 \
  -Dpackaging=jar

# 3. 验证安装
mvn dependency:resolve
```

### 步骤2：配置application.yml

```yaml
la:
  oss:
    type: HUAWEI  # 指定使用华为云OBS
    huawei:
      access-key: your-access-key-id          # 华为云AccessKey
      secret-key: your-secret-access-key      # 华为云SecretKey
      endpoint: obs.cn-north-4.myhuaweicloud.com  # OBS endpoint
      bucket-name: your-bucket-name           # 存储桶名称
      domain: https://your-custom-domain.com  # 可选，自定义域名
```

### 步骤3：配置OBS存储桶CORS

在华为云OBS控制台配置CORS规则：

```json
{
  "AllowedOrigin": ["*"],
  "AllowedMethod": ["GET", "POST", "PUT", "DELETE", "HEAD"],
  "AllowedHeader": ["*"],
  "ExposeHeader": ["ETag", "x-obs-request-id"],
  "MaxAgeSeconds": 3600
}
```

### 步骤4：使用示例

#### 后端上传

```java
@Service
public class FileService {
    @Autowired
    private OssService ossService;
    
    @Autowired
    private DatePathStrategy datePathStrategy;
    
    public String uploadFile(MultipartFile file) {
        return ossService.upload(file, FileType.AVATAR, datePathStrategy);
    }
}
```

#### 前端直传

```java
@RestController
@RequestMapping("/api/oss")
public class OssController {
    @Autowired
    private OssService ossService;
    
    @GetMapping("/direct-upload-policy/{fileType}")
    public Result<Map<String, Object>> getDirectUploadPolicy(@PathVariable String fileType) {
        FileType type = FileType.getByPath(fileType);
        Map<String, Object> policy = ossService.getDirectUploadPolicy(type);
        return Result.success(policy);
    }
}
```

## 常见问题

### Q1: Maven依赖下载失败

**问题**：执行`mvn dependency:resolve`时提示找不到华为云OBS SDK。

**解决方案**：
1. 确认已按照步骤1手动安装SDK到本地Maven仓库
2. 检查安装命令中的groupId、artifactId、version是否正确
3. 执行`mvn clean`清理缓存后重试

### Q2: 编译时找不到ObsClient类

**问题**：IDE提示`com.obs.services.ObsClient`类不存在。

**解决方案**：
1. 确认SDK已正确安装到本地Maven仓库
2. 在IDE中刷新Maven项目（IDEA: 右键项目 -> Maven -> Reload Project）
3. 如果仍然报错，尝试清理并重新构建项目

### Q3: 上传文件失败，提示Access Denied

**问题**：上传文件时提示权限不足。

**解决方案**：
1. 检查AccessKey和SecretKey是否正确
2. 确认该AccessKey有权限访问指定的存储桶
3. 在华为云IAM中检查用户权限配置

### Q4: 前端直传失败，提示CORS错误

**问题**：前端直传时浏览器提示CORS错误。

**解决方案**：
1. 按照步骤3配置存储桶的CORS规则
2. 确保CORS规则中的AllowedOrigin包含前端域名
3. 检查AllowedMethod是否包含POST方法

## 华为云OBS地域节点

| 地域 | Endpoint |
|------|----------|
| 华北-北京一 | obs.cn-north-1.myhuaweicloud.com |
| 华北-北京四 | obs.cn-north-4.myhuaweicloud.com |
| 华东-上海一 | obs.cn-east-3.myhuaweicloud.com |
| 华东-上海二 | obs.cn-east-2.myhuaweicloud.com |
| 华南-广州 | obs.cn-south-1.myhuaweicloud.com |
| 西南-贵阳一 | obs.cn-southwest-2.myhuaweicloud.com |
| 亚太-香港 | obs.ap-southeast-1.myhuaweicloud.com |
| 亚太-曼谷 | obs.ap-southeast-2.myhuaweicloud.com |
| 亚太-新加坡 | obs.ap-southeast-3.myhuaweicloud.com |

## 支持的文件类型

| 文件类型 | 枚举值 | 存储路径前缀 |
|---------|--------|-------------|
| 广告图片 | FileType.AD | ad/ |
| 文章图片 | FileType.ARTICLE | article/ |
| 用户头像 | FileType.AVATAR | avatar/ |
| 身份证 | FileType.IDCARD | idcard/ |
| 企业资质 | FileType.ENTERPRISE | enterprise/ |
| 登记文件 | FileType.CHECK | check/ |
| 二维码 | FileType.QRCODE | qrcode/ |
| 其他 | FileType.OTHER | other/ |

## 相关文档

- [华为云OBS集成说明（完整版）](./华为云OBS集成说明.md)
- [华为云OBS官方文档](https://support.huaweicloud.com/obs/index.html)
- [华为云OBS Java SDK文档](https://support.huaweicloud.com/sdk-java-devg-obs/obs_21_0001.html)

## 技术支持

如有问题，请联系：
- 项目维护者：wuhao
- 创建日期：2025-11-07




