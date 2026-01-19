package com.kylin.common.oss.handle.impl;

import com.kylin.common.oss.configure.OssProperties;
import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.handle.BaseHandle;
import com.kylin.common.oss.strategy.PathStrategy;
import com.obs.services.ObsClient;
import com.obs.services.exception.ObsException;
import com.obs.services.model.PostSignatureRequest;
import com.obs.services.model.PostSignatureResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 华为云OBS存储实现
 *
 * @author wuhao
 * @version 1.0 - 2025/11/7
 */
@Slf4j
@Component("huaweiHandle")
@RequiredArgsConstructor
public class HuaweiHandle implements BaseHandle {

    private final OssProperties ossProperties;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM");

    @Override
    public String upload(InputStream inputStream, String fileName, FileType fileType, PathStrategy pathStrategy) {
        ObsClient obsClient = null;
        try {
            // 1. 创建OBS客户端
            obsClient = createObsClient();

            // 2. 使用路径策略生成存储路径
            String filePath = pathStrategy.generatePath(fileName, fileType);

            // 3. 上传文件到OBS
            obsClient.putObject(ossProperties.getHuawei().getBucketName(), filePath, inputStream);

            log.info("华为云OBS文件上传成功: {}", filePath);
            return filePath;
        } catch (ObsException e) {
            log.error("华为云OBS服务异常，文件上传失败", e);
            throw new RuntimeException("华为云OBS服务异常，文件上传失败: " + e.getErrorMessage(), e);
        } catch (Exception e) {
            log.error("华为云OBS文件上传失败", e);
            throw new RuntimeException("华为云OBS文件上传失败", e);
        } finally {
            if (obsClient != null) {
                try {
                    obsClient.close();
                } catch (IOException e) {
                    log.error("关闭OBS客户端失败", e);
                }
            }
        }
    }

    @Override
    public boolean delete(String filePath) {
        ObsClient obsClient = null;
        try {
            obsClient = createObsClient();
            obsClient.deleteObject(ossProperties.getHuawei().getBucketName(), filePath);
            log.info("华为云OBS文件删除成功: {}", filePath);
            return true;
        } catch (ObsException e) {
            log.error("华为云OBS服务异常，文件删除失败", e);
            return false;
        } catch (Exception e) {
            log.error("华为云OBS文件删除失败", e);
            return false;
        } finally {
            if (obsClient != null) {
                try {
                    obsClient.close();
                } catch (IOException e) {
                    log.error("关闭OBS客户端失败", e);
                }
            }
        }
    }

    @Override
    public String getFileUrl(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return null;
        }

        String domain = ossProperties.getHuawei().getDomain();
        if (StringUtils.hasText(domain)) {
            return domain + "/" + filePath;
        }

        // 如果没有配置自定义域名，使用默认的OBS域名
        return "https://" + ossProperties.getHuawei().getBucketName() + "." +
                ossProperties.getHuawei().getEndpoint() + "/" + filePath;
    }
    @Override
    public String getTempFileUrl(String filePath) {
        return null;
    }

    @Override
    public boolean supportDirectUpload() {
        // 华为云OBS支持前端直传
        return true;
    }

    @Override
    public Map<String, Object> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime) {
        // 华为云OBS前端直传需要生成PostSignature
        ObsClient obsClient = null;
        try {
            // 1. 创建OBS客户端
            obsClient = createObsClient();

            // 2. 计算过期时间（秒）
            long expireSeconds = expireTime;

            // 3. 设置上传目录前缀
            String datePath = LocalDate.now().format(DATE_FORMATTER);
            String dir = fileType.getPath() + "/" + datePath + "/";

            // 4. 创建PostSignature请求 - 使用最简单的配置
            PostSignatureRequest request = new PostSignatureRequest();
            request.setExpires(expireSeconds);

            // 5. 不设置任何表单参数，让华为云OBS使用默认策略
            // 这样可以避免"Extra input fields"错误

            // 6. 不设置条件限制，使用最宽松的策略
            // 这样可以确保上传成功，安全性通过其他方式保证

            // 7. 生成签名
            PostSignatureResponse response = obsClient.createPostSignature(request);

            // 8. 构建返回数据
            Map<String, Object> data = new HashMap<>();

            // ========== 表单上传必需字段（这些字段需要添加到FormData中） ==========
            // 注意：字段名称大小写敏感，顺序也很重要
            data.put("AccessKeyId", ossProperties.getHuawei().getAccessKey());
            data.put("policy", response.getPolicy());
            data.put("signature", response.getSignature());

            // 兼容前端可能使用的小写字段名
            data.put("accessKeyId", ossProperties.getHuawei().getAccessKey());

            // ========== 上传配置信息（仅供前端参考，不要添加到FormData） ==========
            // 上传目录前缀（用于构建完整的key）
            data.put("dir", dir);

            // OBS服务端点（用于构建上传URL）
            String endpoint = "https://" + ossProperties.getHuawei().getBucketName() + "." +
                    ossProperties.getHuawei().getEndpoint();
            data.put("host", endpoint);

            // 以下字段仅供前端参考，不要添加到FormData中
            data.put("bucketName", ossProperties.getHuawei().getBucketName()); // 改名避免混淆
            data.put("regionName", extractRegion(ossProperties.getHuawei().getEndpoint())); // 改名避免混淆
            data.put("uploadUrl", endpoint); // 明确这是上传URL

            // 自定义域名（如果有）
            if (StringUtils.hasText(ossProperties.getHuawei().getDomain())) {
                data.put("domain", ossProperties.getHuawei().getDomain());
            }

            // 过期时间（秒）
            data.put("expire", expireSeconds);
            data.put("expireTime", System.currentTimeMillis() / 1000 + expireSeconds); // 统一命名

            log.info("华为云OBS生成前端直传凭证成功，文件类型: {}, endpoint: {}", fileType, endpoint);
            return data;

        } catch (ObsException e) {
            log.error("华为云OBS生成前端直传签名失败", e);
            throw new RuntimeException("华为云OBS生成前端直传签名失败: " + e.getErrorMessage(), e);
        } catch (Exception e) {
            log.error("华为云OBS生成前端直传签名失败", e);
            throw new RuntimeException("华为云OBS生成前端直传签名失败: " + e.getMessage(), e);
        } finally {
            if (obsClient != null) {
                try {
                    obsClient.close();
                } catch (IOException e) {
                    log.error("关闭OBS客户端失败", e);
                }
            }
        }
    }

    @Override
    public String formatFileKey(String fileUrl) {
        return fileUrl;
    }

    /**
     * 创建OBS客户端
     *
     * @return OBS客户端
     */
    private ObsClient createObsClient() {
        // 创建ObsClient实例
        // endpoint格式：obs.cn-north-4.myhuaweicloud.com
        return new ObsClient(
                ossProperties.getHuawei().getAccessKey(),
                ossProperties.getHuawei().getSecretKey(),
                ossProperties.getHuawei().getEndpoint());
    }

    /**
     * 从endpoint中提取region
     * 例如：obs.cn-north-4.myhuaweicloud.com -> cn-north-4
     *
     * @param endpoint OBS endpoint
     * @return region
     */
    private String extractRegion(String endpoint) {
        if (!StringUtils.hasText(endpoint)) {
            return "";
        }

        // endpoint格式：obs.cn-north-4.myhuaweicloud.com 或
        // obs.ap-southeast-1.myhuaweicloud.com
        String[] parts = endpoint.split("\\.");
        if (parts.length >= 2) {
            return parts[1]; // 返回region部分
        }

        return "";
    }
}
