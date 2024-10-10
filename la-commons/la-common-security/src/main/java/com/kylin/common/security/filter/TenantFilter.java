package com.kylin.common.security.filter;

import javax.servlet.Filter;

/**
 * 定义一个空的租户管理器，在saas模块中实现
 * 为什么要在这里定义一个过滤器，是需要这个过滤器在springsecurity的过滤器链之前执行
 * @author wuhao
 * @version 1.0 - 2024/2/27
 */
public interface TenantFilter extends Filter {

}
