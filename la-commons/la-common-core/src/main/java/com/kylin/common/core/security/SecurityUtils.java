package com.kylin.common.core.security;

import cn.dev33.satoken.secure.SaSecureUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson.JSONObject;
import com.kylin.common.core.security.domin.LoginUser;

/**
 * 权限获取工具类
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
public class SecurityUtils
{

    private static final String SESSION_LOGIN_USER_NAME = "loginUser";

    /**
     * 获取登录用户ID
     * @author wuhao
     * @version 1.0 - 2025/8/14
     */
    public static Long getUserId() {
        return StpUtil.getLoginIdAsLong();
    }


    /**
     * 获取登录用户对象
     */
    public static LoginUser getLoginUser() {
        Object loginUser = StpUtil.getSession().get(SESSION_LOGIN_USER_NAME);
        if (loginUser instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) loginUser;
            return jsonObject.toJavaObject(LoginUser.class);
        }
        return (LoginUser)loginUser ;
    }


    /**
     * 登录用户对象放入session中
     */
    public static void setLoginUser(LoginUser loginUser) {
        StpUtil.getSession().set(SESSION_LOGIN_USER_NAME, loginUser);
    }

    /**
     * 生成BCryptPasswordEncoder密码
     *
     * @param password 密码
     * @return 加密字符串
     *
     * @since 2.2.1 modify by aes加密
     */
    public static String encryptPassword(String password)
    {
        return SaSecureUtil.md5(password);
    }

    /**
     * 判断密码是否相同
     *
     * @param rawPassword 真实密码
     * @param encodedPassword 加密后字符
     * @return 结果
     *
     * @since 2.2.1 modify by aes加密
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword)
    {
        return SaSecureUtil.md5(rawPassword).equals(encodedPassword);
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


    public static void main(String[] args) {
        System.out.println(encryptPassword("User@123"));
    }
}
