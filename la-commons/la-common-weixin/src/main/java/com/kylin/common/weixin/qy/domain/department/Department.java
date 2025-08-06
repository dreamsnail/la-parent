package com.kylin.common.weixin.qy.domain.department;

import lombok.Data;

import java.util.List;

/**
 * 部门信息对象
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
@Data
public class Department {

    /** 部门ID */
    private Long id;
    /** 部门名称 */
    private String name;
    /** 英文名称 */
    private String nameEn;
    /** 部门负责人的UserID */
    private List<String> departmentLeader;
    /** 父部门id。根部门为1 */
    private Long parentid;
    /** 在父部门中的次序值 */
    private Long order;
}
