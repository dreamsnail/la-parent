# OSS 模块架构重构说明

## 重构背景

原始的实现将前端直传功能写死在独立的 DirectUploadService 中，只支持阿里云 OSS，不利于后期扩展其他云存储提供商（如腾讯云 COS）。

## 重构目标

1. **统一架构** - 将前端直传功能集成到现有的 OSS 架构中
2. **易于扩展** - 支持多种云存储提供商的无缝扩展
3. **配置驱动** - 通过配置文件切换不同的存储类型
4. **保持兼容** - 保持原有 API 的兼容性

## 重构内容

### 1. 接口层面的变更

#### BaseHandle 接口扩展

```java
public interface BaseHandle {
    // 原有方法...

    // 新增方法
    boolean supportDirectUpload();
    Map<String, String> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime);
}
```

#### OssService 接口扩展

```java
public interface OssService {
    // 原有方法...

    // 新增方法
    boolean supportDirectUpload();
    Map<String, Object> getDirectUploadPolicy(FileType fileType, Long maxFileSize, Long expireTime);
    Map<String, Object> getDirectUploadPolicy(FileType fileType);
}
```

### 2. 实现层面的变更

#### AliyunHandle 实现前端直传

- ✅ 实现 `supportDirectUpload()` 返回 `true`
- ✅ 实现 `generateDirectUploadPolicy()` 生成阿里云 OSS 直传凭证

#### LocalHandle 实现前端直传

- ✅ 实现 `supportDirectUpload()` 返回 `false`
- ✅ 实现 `generateDirectUploadPolicy()` 返回 `null`

#### OssServiceImpl 集成前端直传

- ✅ 通过 Handle 的抽象实现多云支持
- ✅ 统一的错误处理和日志记录

### 3. 删除的独立实现

- ❌ `DirectUploadService.java` - 已删除
- ❌ `DirectUploadServiceImpl.java` - 已删除

### 4. 扩展性示例

- ✅ `TencentHandle.java` - 腾讯云 COS 处理器示例（展示如何扩展）

## 重构优势

### 🔄 统一的架构设计

```java
// 重构前：需要注入两个服务
@Autowired private OssService ossService;
@Autowired private DirectUploadService directUploadService;

// 重构后：只需要一个服务
@Autowired private OssService ossService;

// 检查是否支持前端直传
boolean supportDirectUpload = ossService.supportDirectUpload();

// 获取上传凭证
Map<String, Object> policy = ossService.getDirectUploadPolicy(FileType.AVATAR);
```

### 🎯 易于扩展新的存储提供商

扩展腾讯云 COS 只需要 4 步：

1. **实现 Handle**

```java
@Component("tencentHandle")
public class TencentHandle implements BaseHandle {
    @Override
    public boolean supportDirectUpload() { return true; }

    @Override
    public Map<String, String> generateDirectUploadPolicy(...) {
        // 腾讯云COS直传逻辑
    }
}
```

2. **添加配置类型**

```java
public enum Type { LOCAL, ALIYUN, TENCENT }
```

3. **添加配置属性**

```java
@Data
public static class Tencent {
    private String secretId;
    private String secretKey;
    // ...
}
```

4. **更新自动配置**

```properties
# spring.factories
com.kylin.common.oss.handle.impl.TencentHandle,\
```

### 🔧 配置驱动的存储切换

```yaml
la:
  oss:
    # 只需要修改type，其他代码无需变更
    type: TENCENT # LOCAL / ALIYUN / TENCENT
```

### 🚀 统一的前端直传体验

所有存储提供商使用相同的 API：

```bash
GET /api/oss/direct-upload-policy/avatar
```

响应格式统一：

```json
{
  "code": 200,
  "message": "获取上传凭证成功",
  "data": {
    // 各云厂商的具体参数
  }
}
```

## 使用示例

### 检查直传支持

```java
@Service
public class FileService {
    @Autowired private OssService ossService;

    public boolean canDirectUpload() {
        return ossService.supportDirectUpload();
    }
}
```

### 获取上传凭证

```java
public Map<String, Object> getUploadCredentials() {
    return ossService.getDirectUploadPolicy(FileType.AVATAR);
}
```

### 业务层使用

```java
@RestController
public class FileController {
    @Autowired private OssService ossService;

    @GetMapping("/upload-policy")
    public Map<String, Object> getUploadPolicy(@RequestParam String fileType) {
        FileType type = FileType.getByPath(fileType);
        return ossService.getDirectUploadPolicy(type);
    }
}
```

## 技术收益

1. **代码复用性** - 前端直传逻辑通过接口抽象，避免重复实现
2. **可维护性** - 统一的错误处理、日志记录和参数校验
3. **可测试性** - 每个 Handle 可以独立测试，职责清晰
4. **扩展性** - 新增存储提供商只需实现接口，无需修改现有代码
5. **一致性** - 所有存储类型使用相同的 API 和配置方式

## 兼容性说明

- ✅ **向后兼容** - 原有的上传 API 保持不变
- ✅ **配置兼容** - 原有的配置文件格式保持不变
- ✅ **API 兼容** - Controller 的 API 路径和参数保持不变

重构后的架构更加清晰、可扩展，为后续接入腾讯云、七牛云等其他存储提供商奠定了良好的基础。
