package com.kylin.common.weixin.miniapp.domain;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一下单参数
 * @author wuhao
 * @version 1.0 - 2023/4/10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnifiedOrderParams {

    /** 商品名称 */
    private String body;
    private String openid;
    /** 订单编号 */
    private String outTradeNo;
    /** 终端IP */
    private String spbillCreateIp;
    /** 云托管环境变量 */
    private String envId;
    /** 子商户ID */
    private String subMchId;
    /** 总费用 */
    private long totalFee;
    /** 结果通知类型 */
    private int callbackType;
    /** 服务名 */
    private String service;
    /** 业务路径 */
    private String path;


    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("body",this.body);
        json.put("openid",this.openid);
        json.put("out_trade_no",this.outTradeNo);
        json.put("spbill_create_ip",this.spbillCreateIp);
        json.put("env_id", this.envId);
        json.put("sub_mch_id",this.subMchId);
        json.put("total_fee",this.totalFee);
        json.put("callback_type", this.callbackType);

        JSONObject container = new JSONObject();
        container.put("service",this.service);
        container.put("path", this.path);
        json.put("container", container);
        return json;
    }
}
