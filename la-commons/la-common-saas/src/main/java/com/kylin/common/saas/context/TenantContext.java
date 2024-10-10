package com.kylin.common.saas.context;

import lombok.Data;

import java.io.Serializable;

/**
 * 请求上下文
 * @author wuhao
 * @version 1.0 - 2024/2/22
 */
@Data
public class TenantContext implements Serializable {

    public TenantContext() {

    }

    public TenantContext(String tenantId) {
        this.tenantId = tenantId;
    }

    /** 租户ID */
    private String tenantId;
}
