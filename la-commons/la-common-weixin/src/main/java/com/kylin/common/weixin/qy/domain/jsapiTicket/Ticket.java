package com.kylin.common.weixin.qy.domain.jsapiTicket;

import lombok.Data;

/**
 * jsapi票据
 * @author wuhao
 * @version 1.0 - 2025/5/15
 */
@Data
public class Ticket {
    private String ticket;
    private Integer expiresIn;
}
