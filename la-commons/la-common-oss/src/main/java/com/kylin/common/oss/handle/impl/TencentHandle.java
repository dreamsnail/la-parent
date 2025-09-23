package com.kylin.common.oss.handle.impl;

import com.kylin.common.oss.configure.OssProperties;
import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.handle.BaseHandle;
import com.kylin.common.oss.strategy.PathStrategy;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sts.v20180813.StsClient;
import com.tencentcloudapi.sts.v20180813.models.Credentials;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 腾讯云COS存储实现（示例，需要添加腾讯云COS SDK依赖）
 * 
 * @author wuhao
 * @version 1.0 - 2025/1/3
 */
@Slf4j
@Component("tencentHandle")
@RequiredArgsConstructor
public class TencentHandle implements BaseHandle {

  private final OssProperties ossProperties;

  @Override
  public String upload(InputStream inputStream, String fileName, FileType fileType, PathStrategy pathStrategy) {
    // TODO: 实现腾讯云COS文件上传
    // 1. 创建COS客户端
    // 2. 使用路径策略生成存储路径
    // 3. 上传文件到COS
    throw new UnsupportedOperationException("腾讯云COS上传功能待实现");
  }

  @Override
  public boolean delete(String filePath) {
    // TODO: 实现腾讯云COS文件删除
    throw new UnsupportedOperationException("腾讯云COS删除功能待实现");
  }

  @Override
  public String getFileUrl(String filePath) {
    if (!StringUtils.hasText(filePath)) {
      return null;
    }

    String domain = ossProperties.getTencent().getDomain();
    if (StringUtils.hasText(domain)) {
      return domain + "/" + filePath;
    }

    // 如果没有配置自定义域名，使用默认的COS域名
    return "https://" + ossProperties.getTencent().getBucketName() + ".cos." +
        ossProperties.getTencent().getRegion() + ".myqcloud.com/" + filePath;
  }

  @Override
  public boolean supportDirectUpload() {
    // 腾讯云COS支持前端直传
    return true;
  }

  @Override
  public Map<String, Object> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime) {
    // 腾讯云COS前端直传需要获取临时密钥
    // 使用STS服务的GetFederationToken接口获取临时访问凭证

    try {
      // 1. 初始化认证信息
      Credential cred = new Credential(
          ossProperties.getTencent().getSecretId(),
          ossProperties.getTencent().getSecretKey());

      // 2. 配置HTTP选项
      HttpProfile httpProfile = new HttpProfile();
      httpProfile.setEndpoint("sts.tencentcloudapi.com");

      // 3. 配置客户端选项
      ClientProfile clientProfile = new ClientProfile();
      clientProfile.setHttpProfile(httpProfile);

      // 4. 初始化STS客户端
      StsClient client = new StsClient(cred, ossProperties.getTencent().getRegion(), clientProfile);

      // 5. 使用GetFederationToken代替AssumeRole
      // GetFederationToken不需要角色ARN，直接为子用户或者主账号生成临时密钥
      com.tencentcloudapi.sts.v20180813.models.GetFederationTokenRequest req = new com.tencentcloudapi.sts.v20180813.models.GetFederationTokenRequest();

      // 设置用户名，用于标识临时会话
      req.setName("cos-upload-session");

      // 策略限制，允许上传操作（包括POST和PUT两种方式）
      String policy = "{\n" +
          "    \"version\": \"2.0\",\n" +
          "    \"statement\": [\n" +
          "        {\n" +
          "            \"action\": [\n" +
          "                \"cos:PutObject\",\n" +
          "                \"cos:PostObject\",\n" +
          "                \"cos:InitiateMultipartUpload\",\n" +
          "                \"cos:UploadPart\",\n" +
          "                \"cos:CompleteMultipartUpload\",\n" +
          "                \"cos:AbortMultipartUpload\"\n" +
          "            ],\n" +
          "            \"effect\": \"allow\",\n" +
          "            \"resource\": [\n" +
          "                \"qcs::cos:" + ossProperties.getTencent().getRegion() + ":uid/"
          + ossProperties.getTencent().getAppId() + ":" + ossProperties.getTencent().getBucketName() + "/*\"\n" +
          "            ]\n" +
          "        }\n" +
          "    ]\n" +
          "}";
      req.setPolicy(policy);

      // 设置密钥有效期
      req.setDurationSeconds(expireTime);

      // 6. 发送请求并获取响应
      com.tencentcloudapi.sts.v20180813.models.GetFederationTokenResponse resp = client.GetFederationToken(req);

      // 7. 处理响应结果
      Credentials credentials = resp.getCredentials();

      Map<String, Object> data = new HashMap<>();
      // 临时密钥信息
      data.put("tmpSecretId", credentials.getTmpSecretId());
      data.put("tmpSecretKey", credentials.getTmpSecretKey());
      data.put("sessionToken", credentials.getToken());
      data.put("expiredTime", resp.getExpiredTime());

      // COS服务信息
      data.put("region", ossProperties.getTencent().getRegion());
      data.put("bucket", ossProperties.getTencent().getBucketName());
      data.put("domain", ossProperties.getTencent().getDomain());

      // 添加完整的COS endpoint信息
      String endpoint = "https://" + ossProperties.getTencent().getBucketName() + ".cos." +
          ossProperties.getTencent().getRegion() + ".myqcloud.com";
      data.put("endpoint", endpoint);

      return data;

    } catch (TencentCloudSDKException e) {
      log.error("获取临时密钥失败", e);
      throw new RuntimeException("获取临时密钥失败: " + e.getMessage());
    }
  }

}
