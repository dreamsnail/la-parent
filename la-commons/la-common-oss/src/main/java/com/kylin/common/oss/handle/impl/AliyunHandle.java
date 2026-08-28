package com.kylin.common.oss.handle.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.MatchMode;
import com.aliyun.oss.model.PolicyConditions;
import com.kylin.common.oss.configure.OssProperties;
import com.kylin.common.oss.enums.FileType;
import com.kylin.common.oss.handle.BaseHandle;
import com.kylin.common.oss.strategy.PathStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.net.URL;
/**
 * 阿里云OSS存储实现
 *
 * @author wuhao
 * @version 1.0 - 2025/1/3
 */
@Slf4j
@Component("aliyunHandle")
@RequiredArgsConstructor
public class AliyunHandle implements BaseHandle {

    private final OssProperties ossProperties;

    @Override
    public String upload(InputStream inputStream, String fileName, FileType fileType, PathStrategy pathStrategy) {
        OSS ossClient = null;
        try {
            // 创建OSS客户端
            ossClient = createOSSClient();

            // 使用路径策略生成存储路径
            String filePath = pathStrategy.generatePath(fileName, fileType);

            // 上传文件到OSS
            ossClient.putObject(ossProperties.getAliyun().getBucketName(), filePath, inputStream);

            log.info("文件上传成功: {}", filePath);
            return filePath;
        } catch (Exception e) {
            log.error("阿里云OSS文件上传失败", e);
            throw new RuntimeException("阿里云OSS文件上传失败", e);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    @Override
    public boolean delete(String filePath) {
        OSS ossClient = null;
        try {
            ossClient = createOSSClient();
            ossClient.deleteObject(ossProperties.getAliyun().getBucketName(), filePath);
            log.info("文件删除成功: {}", filePath);
            return true;
        } catch (Exception e) {
            log.error("阿里云OSS文件删除失败", e);
            return false;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    @Override
    public String getTempFileUrl(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return null;
        }
        OSS ossClient = null;
        try {
            Long expireTime = ossProperties.getAliyun().getExpireTime() == null ? 1800L : ossProperties.getAliyun().getExpireTime();
            ossClient = createOSSClient();
            // 设置过期时间
            Date expiration = new Date(System.currentTimeMillis() + ossProperties.getAliyun().getExpireTime() * 1000);
            // 生成 GET 签名 URL
            URL url = ossClient.generatePresignedUrl(ossProperties.getAliyun().getBucketName(), filePath, expiration);
            return url.toString();
        } finally {
            ossClient.shutdown();
        }
    }
    @Override
    public String getFileUrl(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return null;
        }
        return "https://" + ossProperties.getAliyun().getBucketName() + "." + ossProperties.getAliyun().getEndpoint() + "/" + filePath;
    }

    @Override
    public boolean supportDirectUpload() {
        // 阿里云OSS支持前端直传
        return true;
    }

    @Override
    public Map<String, Object> generateDirectUploadPolicy(FileType fileType, long maxFileSize, long expireTime) {
        String dir = fileType.getPath() + "/";
        return generateDirectUploadPolicyInternal(dir, maxFileSize, expireTime);
    }

    /**
     * 内部方法：生成前端直传的签名和Policy
     *
     * @param dir         上传目录前缀
     * @param maxFileSize 最大文件大小（字节）
     * @param expireTime  过期时间（毫秒）
     * @return 包含签名、Policy等信息的Map
     */
    private Map<String, Object> generateDirectUploadPolicyInternal(String dir, long maxFileSize, long expireTime) {
        try {
            OSS ossClient = createOSSClient();

            // 设置上传回调URL（可选）
            long expireEndTime = System.currentTimeMillis() + expireTime * 1000L;
            Date expiration = new Date(expireEndTime);

            // PostObject请求最大可支持的文件大小为5 GB，即CONTENT_LENGTH_RANGE为5*1024*1024*1024。
            PolicyConditions policyConds = new PolicyConditions();
            policyConds.addConditionItem(PolicyConditions.COND_CONTENT_LENGTH_RANGE, 0, maxFileSize);
            policyConds.addConditionItem(MatchMode.StartWith, PolicyConditions.COND_KEY, dir);

            String postPolicy = ossClient.generatePostPolicy(expiration, policyConds);
            byte[] binaryData = postPolicy.getBytes(StandardCharsets.UTF_8);
            String encodedPolicy = BinaryUtil.toBase64String(binaryData);
            String postSignature = ossClient.calculatePostSignature(postPolicy);

            Map<String, Object> respMap = new HashMap<>(16);
            respMap.put("accessid", ossProperties.getAliyun().getAccessKeyId());
            respMap.put("policy", encodedPolicy);
            respMap.put("signature", postSignature);
            respMap.put("dir", dir);
            respMap.put("host", getUploadHost());
            respMap.put("expire", String.valueOf(expireEndTime / 1000));

            ossClient.shutdown();

            return respMap;
        } catch (Exception e) {
            log.error("生成阿里云OSS直传签名失败", e);
            throw new RuntimeException("生成阿里云OSS直传签名失败", e);
        }
    }

    /**
     * 从临时url 中提取key  防止将临时的文件url写入数据库
     * ex ：http://bee-bidding-file.oss-cn-hangzhou.aliyuncs.com/enterprise/1767010859779_2otwns.pdf?Expires=1767160878&OSSAccessKeyId=LTAI5tKyG5Da54VhhEZ6JCAm&Signature=cjKWDY8xtFRbZaeHU3b4PABKNDc%3D
     * 提取出 enterprise/1767010859779_2otwns.pdf
     */

    @Override
    public String formatFileKey(String fileUrl) {
        String fileKey = fileUrl;
        if (!StringUtils.hasText(fileUrl)) {
            return fileKey;
        }
        // 如果包含临时域名，则提取出key
        if (fileUrl.contains(ossProperties.getAliyun().getEndpoint())) {
            // 截取域名
            int beginIndex = fileUrl.indexOf(ossProperties.getAliyun().getEndpoint()) + ossProperties.getAliyun().getEndpoint().length() + 1;
            // 截取后面的参数
            int endIndex = fileUrl.indexOf("?") > 0 ? fileUrl.indexOf("?") : fileUrl.length();
            fileKey = fileUrl.substring(beginIndex, endIndex);
        }
        return fileKey;
    }


    /**
     * 获取上传地址
     *
     * @return 上传地址
     */
    private String getUploadHost() {
        return "https://" + ossProperties.getAliyun().getBucketName() + "." +
                ossProperties.getAliyun().getEndpoint();
    }

    /**
     * 创建OSS客户端
     *
     * @return OSS客户端
     */
    private OSS createOSSClient() {
        return new OSSClientBuilder().build(
                ossProperties.getAliyun().getEndpoint(),
                ossProperties.getAliyun().getAccessKeyId(),
                ossProperties.getAliyun().getAccessKeySecret());
    }
}
