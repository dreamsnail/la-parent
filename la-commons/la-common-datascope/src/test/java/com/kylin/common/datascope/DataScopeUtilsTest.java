package com.kylin.common.datascope;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kylin.common.core.security.SecurityUtils;
import com.kylin.common.core.security.domain.LoginUser;
import com.kylin.common.core.util.SpringUtils;
import com.kylin.common.datascope.service.DataScopeService;
import com.kylin.common.datascope.service.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 4.0：F2/F3 把 @DataScope 从"注解 + AOP + JSqlParser"整个换成了显式调用，
 * 这是安全相关的核心逻辑（决定一个用户能看到哪些数据），改造之后完全没有测试覆盖，
 * 只靠一轮手工构造的多用户场景验证过一次。这里用 mockStatic 隔离 SecurityUtils/
 * SpringUtils 这两个静态依赖，覆盖角色数据权限的几种取值和多角色 OR 合并语义。
 */
class DataScopeUtilsTest {

    private MockedStatic<SecurityUtils> securityUtils;
    private MockedStatic<SpringUtils> springUtils;
    private DataScopeService dataScopeService;

    @BeforeEach
    void setUp() {
        securityUtils = mockStatic(SecurityUtils.class);
        springUtils = mockStatic(SpringUtils.class);
        dataScopeService = mock(DataScopeService.class);
        springUtils.when(() -> SpringUtils.getBean(DataScopeService.class)).thenReturn(dataScopeService);
    }

    @AfterEach
    void tearDown() {
        securityUtils.close();
        springUtils.close();
    }

    private LoginUser loginUser(long userId, Long deptId, String... roleKeys) {
        return LoginUser.builder()
                .userId(userId)
                .username("user" + userId)
                .deptId(deptId)
                .roles(new HashSet<>(java.util.Arrays.asList(roleKeys)))
                .build();
    }

    private Role role(long id, String roleKey, String dataScope) {
        Role role = new Role();
        role.setId(id);
        role.setRoleKey(roleKey);
        role.setDataScope(dataScope);
        return role;
    }

    @Test
    void apply_addsNoCondition_whenNoLoginUser() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(null);
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        assertThat(wrapper.getCustomSqlSegment()).isEmpty();
    }

    @Test
    void apply_addsNoCondition_forSuperAdmin() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(1L, 100L, "admin"));
        securityUtils.when(() -> SecurityUtils.isAdmin(1L)).thenReturn(true);
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        assertThat(wrapper.getCustomSqlSegment()).isEmpty();
        // 管理员短路应该在查角色列表之前就返回，不应该再去查数据权限服务
        verifyNoInteractions(dataScopeService);
    }

    @Test
    void apply_addsNoCondition_whenAnyRoleHasAllDataScope() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(2L, 100L, "normal", "boss"));
        securityUtils.when(() -> SecurityUtils.isAdmin(2L)).thenReturn(false);
        when(dataScopeService.getRoleByKey("normal")).thenReturn(role(10L, "normal", DataScopeUtils.DATA_SCOPE_DEPT));
        when(dataScopeService.getRoleByKey("boss")).thenReturn(role(11L, "boss", DataScopeUtils.DATA_SCOPE_ALL));
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        // 多角色只要有一个是"全部数据权限"，就不加过滤——取最宽松的那个
        assertThat(wrapper.getCustomSqlSegment()).isEmpty();
    }

    @Test
    void apply_deptScope_filtersByCurrentUsersDept() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(2L, 200L, "dept_role"));
        securityUtils.when(() -> SecurityUtils.isAdmin(2L)).thenReturn(false);
        when(dataScopeService.getRoleByKey("dept_role")).thenReturn(role(10L, "dept_role", DataScopeUtils.DATA_SCOPE_DEPT));
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        assertThat(wrapper.getCustomSqlSegment()).contains("dept_id =");
        assertThat(wrapper.getParamNameValuePairs()).containsValue(200L);
    }

    @Test
    void apply_selfScope_filtersByCurrentUserId() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(3L, 200L, "self_role"));
        securityUtils.when(() -> SecurityUtils.isAdmin(3L)).thenReturn(false);
        when(dataScopeService.getRoleByKey("self_role")).thenReturn(role(12L, "self_role", DataScopeUtils.DATA_SCOPE_SELF));
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        assertThat(wrapper.getCustomSqlSegment()).contains("create_by =");
        assertThat(wrapper.getParamNameValuePairs()).containsValue(3L);
    }

    @Test
    void apply_customScope_usesInSqlAgainstRoleDeptTable() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(4L, 200L, "custom_role"));
        securityUtils.when(() -> SecurityUtils.isAdmin(4L)).thenReturn(false);
        when(dataScopeService.getRoleByKey("custom_role")).thenReturn(role(20L, "custom_role", DataScopeUtils.DATA_SCOPE_CUSTOM));
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        assertThat(wrapper.getCustomSqlSegment())
                .contains("dept_id IN (SELECT dept_id FROM sys_role_dept WHERE role_id = 20)");
    }

    @Test
    void apply_multipleRoles_combinesConditionsWithOr() {
        // 一个用户同时有"本部门"和"仅本人"两个角色——应该是并集（OR），不是交集
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(5L, 300L, "dept_role", "self_role"));
        securityUtils.when(() -> SecurityUtils.isAdmin(5L)).thenReturn(false);
        when(dataScopeService.getRoleByKey("dept_role")).thenReturn(role(10L, "dept_role", DataScopeUtils.DATA_SCOPE_DEPT));
        when(dataScopeService.getRoleByKey("self_role")).thenReturn(role(12L, "self_role", DataScopeUtils.DATA_SCOPE_SELF));
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        String sql = wrapper.getCustomSqlSegment();
        assertThat(sql).contains("dept_id =").contains("create_by =").contains(" OR ");
    }

    @Test
    void apply_userWithNoRoles_skipsFilteringInsteadOfLockingOutAllData() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(6L, 100L));
        securityUtils.when(() -> SecurityUtils.isAdmin(6L)).thenReturn(false);
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        assertThat(wrapper.getCustomSqlSegment()).isEmpty();
        verifyNoInteractions(dataScopeService);
    }

    @Test
    void apply_roleNotFoundInDataScopeService_skipsFiltering() {
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(7L, 100L, "ghost_role"));
        securityUtils.when(() -> SecurityUtils.isAdmin(7L)).thenReturn(false);
        when(dataScopeService.getRoleByKey("ghost_role")).thenReturn(null);
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, "dept_id", "create_by");

        assertThat(wrapper.getCustomSqlSegment()).isEmpty();
    }

    @Test
    void apply_deptScope_withoutDeptColumn_ignoresConditionInsteadOfThrowing() {
        // 调用方没传 deptColumn（比如这张表压根没有部门字段），这个角色的条件应该被忽略，
        // 而不是抛异常或者拼出一个非法的 SQL
        securityUtils.when(SecurityUtils::getLoginUser).thenReturn(loginUser(8L, 200L, "dept_role"));
        securityUtils.when(() -> SecurityUtils.isAdmin(8L)).thenReturn(false);
        when(dataScopeService.getRoleByKey("dept_role")).thenReturn(role(10L, "dept_role", DataScopeUtils.DATA_SCOPE_DEPT));
        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        DataScopeUtils.apply(wrapper, null, "create_by");

        assertThat(wrapper.getCustomSqlSegment()).isEmpty();
    }
}
