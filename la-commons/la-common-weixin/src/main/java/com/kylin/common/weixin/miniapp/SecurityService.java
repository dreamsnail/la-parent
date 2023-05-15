package com.kylin.common.weixin.miniapp;

import com.alibaba.fastjson.JSONObject;
import com.kylin.common.weixin.util.WxRequest;

/**
 * @author wuhao
 * @version 1.0 - 2023/4/23
 */
public class SecurityService {

    /**
     * 文本内容安全识别
     */
    private static final String ACCESS_TOKEN_URL = "/wxa/msg_sec_check";

    /**
     * 文本内容安全识别
     * @param content 文本内容
     * @param scene 场景值：场景枚举值（1 资料；2 评论；3 论坛；4 社交日志）
     * @param openid 用户openid
     *
     * @version 1.0  by wuhao at 2019-03-04
     */
    public static JSONObject msgSecCheck(String content, int scene, String openid){
        JSONObject params = new JSONObject();
        params.put("openid",openid);
        params.put("scene",scene);
        params.put("version",2);
        params.put("content",content);
        return WxRequest.post(ACCESS_TOKEN_URL, params.toJSONString());
    }

}
