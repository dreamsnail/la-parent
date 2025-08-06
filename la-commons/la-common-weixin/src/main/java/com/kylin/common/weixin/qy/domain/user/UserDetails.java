package com.kylin.common.weixin.qy.domain.user;

import lombok.Data;

/**
 * @author wuhao
 * @version 1.0 - 2025/5/15
 */
@Data
public class UserDetails {

    private String userid;
    private String name;
    private String mobile;
    private String gender;
    private String email;
    private String avatar;
    private String qrCode;
    private String bizEmail;
    private String address;
}
