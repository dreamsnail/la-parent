package com.kylin.common.core.security;

import cn.dev33.satoken.secure.SaSecureUtil;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 4.0：密码哈希/校验逻辑此前完全没有测试覆盖，S3（加盐 SHA-256 改造）和渐进式迁移
 * （兼容旧 MD5 格式）都是安全相关的关键路径，靠人工点验证不够，补上单元测试。
 */
class SecurityUtilsTest {

    @Test
    void encryptPassword_producesSaltHashFormatWithRandomSalt() {
        String encoded1 = SecurityUtils.encryptPassword("Passw0rd!");
        String encoded2 = SecurityUtils.encryptPassword("Passw0rd!");

        assertThat(encoded1).contains("$$");
        assertThat(encoded2).contains("$$");
        // 同一个密码两次加密，盐不同，最终哈希也应该不同——不能出现"同密码同哈希"
        assertThat(encoded1).isNotEqualTo(encoded2);

        String salt = encoded1.split("\\$\\$", 2)[0];
        assertThat(salt).hasSize(32); // 16 字节随机盐，十六进制编码后 32 个字符
    }

    @Test
    void matchesPassword_roundTripsWithNewlyEncryptedPassword() {
        String encoded = SecurityUtils.encryptPassword("Passw0rd!");

        assertThat(SecurityUtils.matchesPassword("Passw0rd!", encoded)).isTrue();
        assertThat(SecurityUtils.matchesPassword("wrong-password", encoded)).isFalse();
    }

    @Test
    void matchesPassword_stillAcceptsLegacyUnsaltedMd5Format() {
        // 4.0 之前存量用户的密码是不加盐 MD5，登录时必须还能校验通过，
        // 由 PasswordLoginHandler 在校验通过后再升级成新格式，不强制存量用户改密码。
        String legacyHash = SaSecureUtil.md5("OldPassw0rd!");

        assertThat(SecurityUtils.isLegacyHash(legacyHash)).isTrue();
        assertThat(SecurityUtils.matchesPassword("OldPassw0rd!", legacyHash)).isTrue();
        assertThat(SecurityUtils.matchesPassword("wrong-password", legacyHash)).isFalse();
    }

    @Test
    void matchesPassword_returnsFalseForBlankEncodedPassword() {
        assertThat(SecurityUtils.matchesPassword("anything", null)).isFalse();
        assertThat(SecurityUtils.matchesPassword("anything", "")).isFalse();
        assertThat(SecurityUtils.matchesPassword("anything", "   ")).isFalse();
    }

    @Test
    void isLegacyHash_distinguishesOldFormatFromNewSaltHashFormat() {
        String legacyHash = SaSecureUtil.md5("whatever");
        String newFormatHash = SecurityUtils.encryptPassword("whatever");

        assertThat(SecurityUtils.isLegacyHash(legacyHash)).isTrue();
        assertThat(SecurityUtils.isLegacyHash(newFormatHash)).isFalse();
        assertThat(SecurityUtils.isLegacyHash(null)).isFalse();
        assertThat(SecurityUtils.isLegacyHash("")).isFalse();
    }

    @Test
    void isAdmin_onlyTrueForUserIdOne() {
        assertThat(SecurityUtils.isAdmin(1L)).isTrue();
        assertThat(SecurityUtils.isAdmin(2L)).isFalse();
        assertThat(SecurityUtils.isAdmin(null)).isFalse();
    }
}
