package com.kylin.common.core.security.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 登录用户身份权限
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginUser {
    /**
     * 用户ID，必填
     */
    private Long userId;
    
    /** 用户名 */
    private String username;
    
    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickName;

    /** 头像 */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** openid */
    private String openid;
    
    /** 部门ID */
    private Long deptId;

    /** 角色集合 */
    private Set<String> roles;

    /** 启用 */
    private boolean enable = true;

}
