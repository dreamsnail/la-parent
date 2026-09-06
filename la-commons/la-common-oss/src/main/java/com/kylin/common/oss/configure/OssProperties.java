package com.kylin.common.oss.configure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * OSS配置
 *
 * @author wuhao
 * @version 1.0.0 - 2025/5/9
 */
@Data
@ConfigurationProperties(prefix = "la.oss")
public class OssProperties {

    /** 存储类型，默认本地存储 */
    private Type type = Type.LOCAL;

    /** 本地存储配置 */
    private Local local = new Local();

    /** 腾讯云配置 */
    private Tencent tencent = new Tencent();

    /** 阿里云配置 */
    private Aliyun aliyun = new Aliyun();

    /** 华为云配置 */
    private Huawei huawei = new Huawei();

    /**
     * 4.0：去掉了 QINIU/JDCLOUD 这两个枚举值——它们一直只有配置项，没有对应的 BaseHandle
     * 实现类，选中会在运行时直接抛 RuntimeException。真要支持七牛云/京东云，
     * 先把对应的 BaseHandle 实现补上，再把枚举值加回来。
     */
    public enum Type {
        /**
         * 本地
         */
        LOCAL,
        /**
         * 腾讯云
         */
        TENCENT,
        /**
         * 阿里云
         */
        ALIYUN,
        /**
         * 华为云
         */
        HUAWEI;
    }

    @Data
    public static class Local {
        /** 存储路径 */
        private String path = "/upload";
        /** 访问域名 */
        private String domain = "http://localhost:8080";
    }

    @Data
    public static class Tencent {
        /** 腾讯云 SecretId */
        private String secretId;
        /** 腾讯云 SecretKey */
        private String secretKey;
        /** 腾讯云 COS 地域 */
        private String region;
        /** 腾讯云 COS 存储桶名称 */
        private String bucketName;
        /** 访问域名 */
        private String domain;
        /** 应用APPID */
        private String appId;
        /**
         * 临时密钥有效期，单位秒，默认1800秒(30分钟)
         */
        private int durationSeconds = 1800;
    }

    @Data
    public static class Aliyun {
        /** 阿里云 AccessKey ID */
        private String accessKeyId;
        /** 阿里云 AccessKey Secret */
        private String accessKeySecret;
        /** 阿里云 OSS 地域 */
        private String endpoint;
        /** 阿里云 OSS 存储桶名称 */
        private String bucketName;
        /** 访问域名 */
        private String domain;
        /** 临时连接失效时间 默认1800秒(30分钟) */
        private Long expireTime = 1800L;
    }

    @Data
    public static class Huawei {
        /** 华为云 AccessKey */
        private String accessKey;
        /** 华为云 SecretKey */
        private String secretKey;
        /** 华为云 OBS 地域 */
        private String endpoint;
        /** 华为云 OBS 存储桶名称 */
        private String bucketName;
        /** 访问域名 */
        private String domain;
    }
}
