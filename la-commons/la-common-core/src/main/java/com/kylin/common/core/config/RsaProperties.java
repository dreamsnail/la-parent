package com.kylin.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @Rsa 注解用到的密钥对，改由宿主应用通过配置注入，不再把密钥硬编码在框架源码里。
 * 对应配置项：la.rsa.private-key / la.rsa.public-key / la.rsa.pass。
 * 通过 RsaAspect 上的 @EnableConfigurationProperties 注册，不需要单独走组件扫描/AutoConfiguration.imports。
 *
 * @author wuhao
 * @version 2.0 - 4.0（原来硬编码在 RsaAspect 里的密钥迁到这里）
 */
@Data
@ConfigurationProperties(prefix = "la.rsa")
public class RsaProperties {

    /** RSA 私钥，用于解密前端加密上来的请求参数 */
    private String privateKey;

    /** RSA 公钥，预留给前端加密场景使用 */
    private String publicKey;

    /**
     * 跳过 RSA 解密校验的口令。
     * 出于安全考虑不再提供默认值——必须由宿主应用显式配置才会生效，
     * 且无论配置了什么值，生产环境（profile=prod）一律不允许跳过，见 RsaAspect。
     */
    private String pass;
}
