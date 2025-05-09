package com.kylin.common.weixin.miniapp.domain;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

/**
 * JSAPI支付参数
 * @author wuhao
 * @version 1.0 - 2024/12/21
 */
@Data
public class JsApiOrderParams {

    /** 商户号 */
    private String mchid;
    /** 订单号 */
    private String outTradeNo;
    /** 应用APPID */
    private String appid;
    /** 商品描述 */
    private String description;
    /** 回调地址 */
    private String notifyUrl;
    /** 支付金额，分 */
    private Long amount;
    /** 用户Openid */
    private String openid;

    public JSONObject toJsonParams()
    {
        JSONObject json = new JSONObject();
        json.put("mchid", this.mchid);
        json.put("out_trade_no", this.outTradeNo);
        json.put("appid", this.appid);
        json.put("description", this.description);
        json.put("notify_url", this.notifyUrl);
        json.put("amount", new JSONObject().fluentPut("total", amount).fluentPut("currency", "CNY"));
        json.put("payer", new JSONObject().fluentPut("openid", openid));
        return json;
    }
    
}
