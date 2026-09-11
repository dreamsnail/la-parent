package com.kylin.common.core.config;

import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

/**
 * 禁止请求参数绑定到 DataEntity 里只供服务端使用的字段。
 * <p>
 * Controller 普遍直接用实体接收查询参数（{@code list(Thing thing)}），而 DataEntity 上的
 * sqlFilter 会被 DataServiceImpl/TreeServiceImpl 原样拼进 WHERE 子句——如果允许从请求绑定，
 * {@code ?sqlFilter=...} 就是一个 SQL 注入入口。queryWrapper 同理，不应由客户端构造。
 * JSON 请求体这条路径由字段上的 {@code @JSONField(deserialize = false)} 挡住。
 *
 * @author wuhao
 * @version 1.0 - 4.0
 */
@ControllerAdvice
public class DataBinderSecurityAdvice {

    static final String[] DISALLOWED_FIELDS = {"sqlFilter", "queryWrapper", "queryWrapper.*"};

    @InitBinder
    public void disallowServerOnlyFields(WebDataBinder binder) {
        binder.setDisallowedFields(DISALLOWED_FIELDS);
    }
}
