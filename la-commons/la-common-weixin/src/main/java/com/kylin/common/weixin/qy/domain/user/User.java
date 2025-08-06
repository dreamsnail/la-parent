package com.kylin.common.weixin.qy.domain.user;

import lombok.Data;

import java.util.List;

/**
 * 成员信息对象
 * 
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
@Data
public class User {

    /** 成员userId */
    private String userid;
    /** 成员名称 */
    private String name;
    /** 成员所属部门id列表 */
    private List<Long> department;
    /** 部门内的排序值，默认为0 */
    private List<Long> order;
    /** 职务信息 */
    private String position;
    /** 手机号码 */
    private String mobile;
    /** 性别 */
    private String gender;
    /** 邮箱 */
    private String email;
    /** 头像 */
    private String avatar;

    // 其他字段需要用到的时候再补充
}
