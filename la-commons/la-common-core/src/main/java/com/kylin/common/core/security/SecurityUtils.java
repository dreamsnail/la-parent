package com.kylin.common.core.security;

import cn.dev33.satoken.secure.SaSecureUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.kylin.common.core.security.domain.LoginUser;
import org.apache.commons.lang3.StringUtils;

import java.security.SecureRandom;

/**
 * 权限获取工具类
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
public class SecurityUtils
{

    private static final String SESSION_LOGIN_USER_NAME = "loginUser";

    /** 加盐哈希存储格式：{salt}$${hash}，中间用两个美元符分隔（哈希/盐都是十六进制，不会天然包含这个分隔符） */
    private static final String SALT_HASH_DELIMITER = "\\$\\$";
    private static final String SALT_HASH_JOINER = "$$";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 获取登录用户ID
     * @author wuhao
     * @version 1.0 - 2025/8/14
     */
    public static Long getUserId() {
        return StpUtil.getLoginIdAsLong();
    }


    /**
     * 获取登录用户对象。
     * 4.0：Sa-Token 的 sa-token-fastjson 序列化模块底层用的其实是 fastjson v1，
     * 从 Redis session 里读出来的对象实际类型是 com.alibaba.fastjson.JSONObject（v1），
     * 不是框架其余部分统一在用的 fastjson2——之前这里 instanceof 判断写死了具体的
     * JSONObject 实现类，等于和 Sa-Token 序列化方式的实现细节强耦合。改成不关心
     * 具体是哪个 JSON 库反序列化出来的 Map 结构，统一走 fastjson2 转一遍。
     */
    public static LoginUser getLoginUser() {
        Object loginUser = StpUtil.getSession().get(SESSION_LOGIN_USER_NAME);
        if (loginUser == null || loginUser instanceof LoginUser) {
            return (LoginUser) loginUser;
        }
        return JSON.parseObject(JSON.toJSONString(loginUser), LoginUser.class);
    }


    /**
     * 登录用户对象放入session中
     */
    public static void setLoginUser(LoginUser loginUser) {
        StpUtil.getSession().set(SESSION_LOGIN_USER_NAME, loginUser);
    }

    /**
     * 生成加盐密码哈希，格式为 {16位随机盐}$${sha256(密码+盐)}。
     * 4.0 之前这里是不加盐的 MD5，密码库泄露后可以直接查彩虹表撞库；
     * 现在改成"随机盐 + SHA-256"，且盐值随每次调用重新生成，不会出现同密码同哈希的情况。
     *
     * @param password 密码
     * @return 加密字符串，直接整体存进 password 列即可，不需要额外维护 salt 列
     *
     * @since 4.0 从不加盐 MD5 改为加盐 SHA-256
     */
    public static String encryptPassword(String password)
    {
        String salt = generateSalt();
        return salt + SALT_HASH_JOINER + SaSecureUtil.sha256BySalt(password, salt);
    }

    /**
     * 判断密码是否相同。
     * 兼容两种格式：
     * 1. 新格式 {salt}$${hash} —— 4.0 起 encryptPassword() 产出的格式；
     * 2. 旧格式（32 位十六进制）—— 历史遗留的不加盐 MD5，校验通过后由调用方
     *    （PasswordLoginHandler）负责用新算法重新加密存库，见 upgradeLegacyHashIfNeeded。
     *    不强制存量用户在升级后统一改密码。
     *
     * @param rawPassword 真实密码
     * @param encodedPassword 加密后字符
     * @return 结果
     *
     * @since 4.0 从不加盐 MD5 改为加盐 SHA-256，保留旧格式的兼容校验
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword)
    {
        if (StringUtils.isBlank(encodedPassword)) {
            return false;
        }
        if (isLegacyHash(encodedPassword)) {
            return SaSecureUtil.md5(rawPassword).equals(encodedPassword);
        }
        String[] parts = encodedPassword.split(SALT_HASH_DELIMITER, 2);
        if (parts.length != 2) {
            return false;
        }
        String salt = parts[0];
        String hash = parts[1];
        return SaSecureUtil.sha256BySalt(rawPassword, salt).equals(hash);
    }

    /**
     * 是否是旧的不加盐 MD5 格式（32 位十六进制，不含新格式的 $$ 分隔符）。
     * 供 PasswordLoginHandler 在登录成功后判断要不要把这个用户的密码升级到新格式。
     *
     * @since 4.0
     */
    public static boolean isLegacyHash(String encodedPassword)
    {
        return StringUtils.isNotBlank(encodedPassword) && !encodedPassword.contains(SALT_HASH_JOINER);
    }

    /** 生成一个 16 字节（32 位十六进制）的随机盐 */
    private static String generateSalt()
    {
        byte[] bytes = new byte[16];
        SECURE_RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }


    /**
     * 是否为管理员
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }
}
