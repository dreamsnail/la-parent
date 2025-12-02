package com.kylin.common.datascope.aspect;

import com.kylin.common.core.security.SecurityUtils;
import com.kylin.common.core.security.domin.LoginUser;
import com.kylin.common.datascope.annotation.DataScope;
import com.kylin.common.datascope.context.DataScopeHolder;
import com.kylin.common.datascope.service.DataScopeService;
import com.kylin.common.datascope.service.Role;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;


/**
 * 数据过滤处理
 *
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
@Aspect
@Component
public class DataScopeAspect {

    private static final Logger log = LoggerFactory.getLogger(DataScopeAspect.class);

    /**
     * 全部数据权限
     */
    public static final String DATA_SCOPE_ALL = "1";

    /**
     * 自定数据权限
     */
    public static final String DATA_SCOPE_CUSTOM = "2";

    /**
     * 部门数据权限
     */
    public static final String DATA_SCOPE_DEPT = "3";

    /**
     * 部门及以下数据权限
     */
    public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";

    /**
     * 仅本人数据权限
     */
    public static final String DATA_SCOPE_SELF = "5";

    /**
     * 数据权限过滤关键字
     */
    public static final String DATA_SCOPE = "dataScope";

    @Autowired
    private DataScopeService dataScopeService;


    // 配置织入点
    @Pointcut("@annotation(com.kylin.common.datascope.annotation.DataScope)")
    public void dataScopePointCut() {
    }

    @Before("dataScopePointCut()")
    public void doBefore(JoinPoint point) throws Throwable {
        handleDataScope(point);
    }

    protected void handleDataScope(final JoinPoint joinPoint) {
        // 获得注解
        DataScope controllerDataScope = getDataScopeAnnotation(joinPoint);
        if (controllerDataScope == null) {
            return;
        }

        // 获取当前的用户
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return;
        }

        // 如果是超级管理员，则不过滤数据
        if (!"admin".equals(loginUser.getUsername())) {
            dataScopeFilter(joinPoint, loginUser, controllerDataScope.deptAlias(),
                    controllerDataScope.userAlias(), controllerDataScope.userField());
        }
    }

    @After("dataScopePointCut()")
    public void doAfter() {
        DataScopeHolder.remove();
    }

    /**
     * 数据范围过滤
     *
     * @param joinPoint 切点
     * @param user      用户
     * @param deptAlias 部门别名
     * @param userAlias 用户别名
     * @param userField 用户字段名
     */
    public void dataScopeFilter(JoinPoint joinPoint, LoginUser user, String deptAlias, String userAlias, String userField) {
        StringBuilder sqlString = new StringBuilder();

        // 检查用户角色是否为空
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            log.warn("用户 {} 没有分配角色,跳过数据权限过滤", user.getUsername());
            return;
        }

        // TODO: 优化多个角色的时候处理方式,当前只取第一个角色
        String roleKey = user.getRoles().iterator().next();
        Role role = dataScopeService.getRoleByKey(roleKey);

        // 检查角色是否存在
        if (role == null) {
            log.warn("角色 {} 不存在,跳过数据权限过滤", roleKey);
            return;
        }

        if (role.getDataScope() == null) {
            log.warn("角色 {} 未配置数据权限范围,跳过数据权限过滤", roleKey);
            return;
        }

        String dataScope = role.getDataScope();
        log.debug("用户 {} 应用数据权限: {}", user.getUsername(), dataScope);

        // 注意: 以下 SQL 拼接使用 String.format,参数来自系统内部(user/role对象),
        // 不是外部输入,相对安全。但建议后续使用 MyBatis 参数化查询优化
        switch (dataScope) {
            case DATA_SCOPE_ALL:
                // 全部数据权限 - 不添加任何过滤条件
                sqlString = new StringBuilder();
                break;
            case DATA_SCOPE_CUSTOM:
                // 自定义数据权限 - 根据角色关联的部门进行过滤（未经过测试）
                if (StringUtils.isNotEmpty(deptAlias)) {
                    sqlString.append(String.format(
                            " OR %s.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE role_id = %s ) ",
                            deptAlias, role.getId()));
                } else {
                    log.warn("自定义数据权限需要指定 deptAlias,当前未指定");
                }
                break;

            case DATA_SCOPE_DEPT:
                // 部门数据权限 - 仅查看本部门数据
                if (StringUtils.isNotEmpty(deptAlias)) {
                    sqlString.append(String.format(" %s.dept_id = %s ", deptAlias, user.getDeptId()));
                } else {
                    sqlString.append(String.format(" dept_id = %s ", user.getDeptId()));
                }
                break;

            case DATA_SCOPE_DEPT_AND_CHILD:
                // 部门及以下数据权限 - 查看本部门及子部门数据
                if (StringUtils.isNotEmpty(deptAlias)) {
                    sqlString.append(String.format(
                            " %s.dept_id IN ( SELECT dept_id FROM sys_dept WHERE dept_id = %s or find_in_set( %s , parent_ids ) )",
                            deptAlias, user.getDeptId(), user.getDeptId()));
                } else {
                    sqlString.append(String.format(
                            " dept_id IN ( SELECT dept_id FROM sys_dept WHERE dept_id = %s or find_in_set( %s , parent_ids ) )",
                            user.getDeptId(), user.getDeptId()));
                }
                break;

            case DATA_SCOPE_SELF:
                // 个人数据权限 - 仅查看本人创建的数据
                if (StringUtils.isNotBlank(userAlias)) {
                    sqlString.append(String.format(" %s.create_by = %s ", userAlias, user.getUserId()));
                } else {
                    sqlString.append(String.format(" create_by = %s ", user.getUserId()));
                }
                break;

            default:
                // 未知的数据权限类型,不添加过滤条件
                log.warn("未知的数据权限类型: {}", dataScope);
                break;
        }

        String finalSql = sqlString.toString();
        if (StringUtils.isNotEmpty(finalSql)) {
            log.debug("生成的数据权限 SQL: {}", finalSql);
        }
        DataScopeHolder.setContext(finalSql);

    }

    /**
     * 获取方法上的 DataScope 注解
     *
     * @param joinPoint 切点
     * @return DataScope 注解,如果不存在则返回 null
     */
    private DataScope getDataScopeAnnotation(JoinPoint joinPoint) {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();

        if (method != null) {
            return method.getAnnotation(DataScope.class);
        }
        return null;
    }
}
