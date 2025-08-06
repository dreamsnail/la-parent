package com.kylin.common.weixin.qy.domain.user;

import lombok.Data;

/**
 * 授权后获取的用户信息
 * @author wuhao
 * @version 1.0 - 2025/5/15
 */
@Data
public class UserInfo {
    private String userid;
    private String userTicket;
}
