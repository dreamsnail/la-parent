package com.kylin.common.datascope.service;

import lombok.Data;

/**
 * 角色对象
 * @author wuhao
 * @version 1.0 - 2023/4/8
 */
@Data
public class Role {
    private long id;
    private String roleName;
    private String roleKey;
    private String dataScope;
}
