package com.kylin.common.weixin.qy.api;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONReader;
import com.kylin.common.weixin.qy.domain.common.ResponseEntity;
import com.kylin.common.weixin.qy.domain.user.User;
import com.kylin.common.weixin.common.util.WxRequest;

/**
 * 企业通讯录相关接口
 * 
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
public class UserApi {

    /**
     * 根据用户ID获取成员信息
     * 
     * @param accessToken 授权accessToken
     * @param userId      用户ID
     * @return
     * @author wuhao
     * @version 1.0.0 - 2025/5/8
     */
    public static ResponseEntity<User> getUserById(String accessToken, String userId) {
        String url = String.format("https://qyapi.weixin.qq.com/cgi-bin/user/get?access_token=%s&userid=%s",
                accessToken, userId);
        JSONObject result = WxRequest.get(url);
        return ResponseEntity.<User>builder()
                .errcode(result.getIntValue("errcode"))
                .errmsg(result.getString("errmsg"))
                .data(result.toJavaObject(User.class, JSONReader.Feature.SupportSmartMatch))
                .build();
    }

}
