package com.kylin.common.datascope;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kylin.common.core.security.SecurityUtils;
import com.kylin.common.core.security.domain.LoginUser;
import com.kylin.common.core.util.SpringUtils;
import com.kylin.common.datascope.service.DataScopeService;
import com.kylin.common.datascope.service.Role;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 数据权限过滤——显式调用版。
 *
 * 4.0 之前的实现是 @DataScope 注解 + AOP 切面 + JSqlParser 语法树重写：注解里要写死
 * deptAlias/userAlias 跟实际 SQL 里的表别名一字不差地对上，SQL 稍微一改就悄悄失效或者
 * 直接报错，而且只取用户第一个角色，多角色场景不对。实际使用下来发现这套机制太"魔法"，
 * 基本没怎么用起来，索性换成显式调用：业务代码在拼 QueryWrapper 的地方自己加一行
 * DataScopeUtils.apply(wrapper, "dept_id", "create_by")，跟框架其余地方
 * "实体自带 queryWrapper，Controller 里显式 .eq()/.like() 拼条件"的风格保持一致，
 * 所见即所得，不依赖别名猜测。
 *
 * 用法举例（单表查询，不需要别名）：
 *   DataScopeUtils.apply(entity.getQueryWrapper(), "dept_id", "create_by");
 *
 * 多表 join 场景下，deptColumn/userColumn 可以直接带上调用方 SQL 里实际用的表别名前缀，
 * 比如 "t1.dept_id"——这个字符串就是显式传进来的实参，改了 join 别名的话，
 * IDE 里一眼能看到这行调用要不要跟着改，不会像原来的注解那样悄悄对不上。
 *
 * @author wuhao
 * @version 2.0 - 4.0（替代原来的 @DataScope 注解 + AOP + JSqlParser 方案）
 */
public class DataScopeUtils {

    private static final Logger log = LoggerFactory.getLogger(DataScopeUtils.class);

    /** 全部数据权限 */
    public static final String DATA_SCOPE_ALL = "1";
    /** 自定数据权限 */
    public static final String DATA_SCOPE_CUSTOM = "2";
    /** 部门数据权限 */
    public static final String DATA_SCOPE_DEPT = "3";
    /** 部门及以下数据权限 */
    public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";
    /** 仅本人数据权限 */
    public static final String DATA_SCOPE_SELF = "5";

    private DataScopeUtils() {
    }

    /**
     * 把当前登录用户的数据权限条件应用到 queryWrapper 上（原地修改，不返回新对象）。
     * 用户是超级管理员，或者任意一个角色配置的是"全部数据权限"，都不添加过滤条件
     * ——多角色时取所有角色里"最宽松"的那个，不是只看第一个角色。
     * 除此之外，每个角色各自算出的过滤条件之间是 OR 关系：只要满足其中一个角色的
     * 数据权限就能看到，这跟"角色是权限的并集"这个直觉一致。
     *
     * @param queryWrapper 要过滤的查询条件，直接在这个对象上追加条件
     * @param deptColumn   部门字段名，比如 "dept_id"；多表 join 需要限定的话传 "t1.dept_id"
     * @param userColumn   创建人字段名，比如 "create_by"；多表 join 需要限定的话传 "t1.create_by"
     */
    public static void apply(QueryWrapper<?> queryWrapper, String deptColumn, String userColumn) {
        LoginUser user = SecurityUtils.getLoginUser();
        if (user == null) {
            return;
        }
        if (SecurityUtils.isAdmin(user.getUserId())) {
            return;
        }

        Set<String> roleKeys = user.getRoles();
        if (roleKeys == null || roleKeys.isEmpty()) {
            log.warn("用户 {} 没有分配角色，跳过数据权限过滤", user.getUsername());
            return;
        }

        DataScopeService dataScopeService = SpringUtils.getBean(DataScopeService.class);
        List<Role> roles = roleKeys.stream()
                .map(dataScopeService::getRoleByKey)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (roles.isEmpty()) {
            log.warn("用户 {} 名下的角色在 sys_role 里都找不到，跳过数据权限过滤", user.getUsername());
            return;
        }

        // 只要有一个角色是"全部数据权限"，就不需要过滤——多角色取并集里最宽松的
        boolean hasAllScope = roles.stream().anyMatch(r -> DATA_SCOPE_ALL.equals(r.getDataScope()));
        if (hasAllScope) {
            return;
        }

        List<Role> effectiveRoles = roles.stream()
                .filter(r -> StringUtils.isNotBlank(r.getDataScope()))
                .collect(Collectors.toList());
        if (effectiveRoles.isEmpty()) {
            log.warn("用户 {} 名下角色都没配置数据权限范围，跳过数据权限过滤", user.getUsername());
            return;
        }

        // 4.0：补单元测试时发现的问题——如果 effectiveRoles 里的角色全部因为缺少必要的
        // 列名参数（比如这张表没有部门字段，调用方没传 deptColumn）而无法生成条件，
        // 下面 queryWrapper.and(w -> {...}) 的 consumer 里就会什么都不添加，
        // 生成出来的是字面意义上的 "WHERE ()"——这是非法 SQL，会在真正执行查询时报语法错误，
        // 而不是像其它"跳过"分支那样安全地退化成不加过滤。这里提前筛掉这些角色，
        // 一个都不剩的话直接跳过整个 and(...) 调用。
        List<Role> applicableRoles = effectiveRoles.stream()
                .filter(r -> canApply(r, deptColumn, userColumn))
                .collect(Collectors.toList());
        if (applicableRoles.isEmpty()) {
            log.warn("用户 {} 名下角色的数据权限类型都缺少必要的列名参数或类型未知，跳过数据权限过滤", user.getUsername());
            return;
        }

        queryWrapper.and(w -> {
            for (int i = 0; i < applicableRoles.size(); i++) {
                if (i > 0) {
                    w.or();
                }
                appendRoleCondition(w, applicableRoles.get(i), user, deptColumn, userColumn);
            }
        });
    }

    /** 判断这个角色的数据权限类型，在给定的列名参数下能不能生成出一个真实条件 */
    private static boolean canApply(Role role, String deptColumn, String userColumn) {
        switch (role.getDataScope()) {
            case DATA_SCOPE_CUSTOM:
            case DATA_SCOPE_DEPT:
            case DATA_SCOPE_DEPT_AND_CHILD:
                if (StringUtils.isBlank(deptColumn)) {
                    log.warn("角色 {} 的数据权限类型需要 deptColumn，但调用方没有传，这个角色的条件被忽略", role.getRoleKey());
                    return false;
                }
                return true;
            case DATA_SCOPE_SELF:
                if (StringUtils.isBlank(userColumn)) {
                    log.warn("角色 {} 是仅本人数据权限，但没有传 userColumn，这个角色的条件被忽略", role.getRoleKey());
                    return false;
                }
                return true;
            default:
                log.warn("角色 {} 的数据权限类型 {} 未知，这个角色的条件被忽略", role.getRoleKey(), role.getDataScope());
                return false;
        }
    }

    /** 拼接单个角色的数据权限条件，调用前必须先经过 canApply 确认可以生成条件 */
    private static void appendRoleCondition(QueryWrapper<?> w, Role role, LoginUser user, String deptColumn, String userColumn) {
        switch (role.getDataScope()) {
            case DATA_SCOPE_CUSTOM:
                w.inSql(deptColumn, "SELECT dept_id FROM sys_role_dept WHERE role_id = " + role.getId());
                break;
            case DATA_SCOPE_DEPT:
                w.eq(deptColumn, user.getDeptId());
                break;
            case DATA_SCOPE_DEPT_AND_CHILD:
                w.inSql(deptColumn, "SELECT dept_id FROM sys_dept WHERE dept_id = " + user.getDeptId()
                        + " OR find_in_set(" + user.getDeptId() + ", parent_ids)");
                break;
            case DATA_SCOPE_SELF:
                w.eq(userColumn, user.getUserId());
                break;
            default:
                // 不会走到这里——canApply 已经把未知类型过滤掉了
                break;
        }
    }
}
