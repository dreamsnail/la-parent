package com.kylin.common.weixin.qy.api;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONReader;
import com.kylin.common.weixin.qy.domain.accesstoken.AccessToken;
import com.kylin.common.weixin.qy.domain.common.ResponseEntity;
import com.kylin.common.weixin.common.util.WxRequest;
import com.kylin.common.weixin.qy.domain.jsapiTicket.Ticket;
import com.kylin.common.weixin.qy.domain.user.UserDetails;
import com.kylin.common.weixin.qy.domain.user.UserInfo;
import org.apache.commons.lang3.StringUtils;

/**
 * 获取企业微信accessToken
 * 
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
public class AuthApi {

        /**
         * 获取接口鉴权token
         * 
         * @param corpid     企业ID
         * @param corpsecret 企业secret
         * @return
         * @version 1.0 by wuhao at 2019-03-04
         */
        public static ResponseEntity<AccessToken> getAccessToken(String corpid, String corpsecret) {
                String url = String.format("https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=%s&corpsecret=%s",
                                corpid,
                                corpsecret);
                JSONObject result = WxRequest.get(url);
                return ResponseEntity.<AccessToken>builder()
                                .errcode(result.getIntValue("errcode"))
                                .errmsg(result.getString("errmsg"))
                                .data(result.toJavaObject(AccessToken.class))
                                .build();
        }

        /**
         * 获取用户id
         * eg. https://developer.work.weixin.qq.com/document/path/91023
         * 
         * @param accessToken
         * @param code
         * @return
         */
        public static ResponseEntity<UserInfo> getUserId(String accessToken, String code) {
                String url = String.format(
                                "https://qyapi.weixin.qq.com/cgi-bin/auth/getuserinfo?access_token=%s&code=%s",
                                accessToken, code);
                JSONObject result = WxRequest.get(url);
                return ResponseEntity.<UserInfo>builder()
                                .errcode(result.getIntValue("errcode"))
                                .errmsg(result.getString("errmsg"))
                                .data(result.toJavaObject(UserInfo.class,  JSONReader.Feature.SupportSmartMatch))
                                .build();
        }

        /**
         * 获取企业级票据
         * @param accessToken
         * @return  
         * @author wuhao
         * @version 1.0.0 - 2025/5/15
         */
        public static ResponseEntity<Ticket> getCropJsapiTicket(String accessToken) {
                String url = String.format("https://qyapi.weixin.qq.com/cgi-bin/get_jsapi_ticket?access_token=%s", accessToken);
                JSONObject result = WxRequest.get(url);
                return ResponseEntity.<Ticket>builder()
                                .errcode(result.getIntValue("errcode"))
                                .errmsg(result.getString("errmsg"))
                                .data(result.toJavaObject(Ticket.class, JSONReader.Feature.SupportSmartMatch))
                                .build();
        }

        /**
         * 获取应用级票据
         * @param accessToken
         * @return
         * @author wuhao
         * @version 1.0.0 - 2025/5/15
         */
        public static ResponseEntity<Ticket> getAgentJsapiTicket(String accessToken) {
                String url = String.format("https://qyapi.weixin.qq.com/cgi-bin/ticket/get?access_token=%s&type=agent_config", accessToken);
                JSONObject result = WxRequest.get(url);
                return ResponseEntity.<Ticket>builder()
                        .errcode(result.getIntValue("errcode"))
                        .errmsg(result.getString("errmsg"))
                        .data(result.toJavaObject(Ticket.class,JSONReader.Feature.SupportSmartMatch))
                        .build();
        }

        /**
         * 用户授权获取详细信息
         * @return
         * @author wuhao
         * @version 1.0.0 - 2025/5/15
         */
        public static ResponseEntity<UserDetails> getUserDetails(String accessToken, String userTicket) {
                String url = String.format("https://qyapi.weixin.qq.com/cgi-bin/auth/getuserdetail?access_token=%s", accessToken);
                JSONObject result = WxRequest.post(url, "{\"user_ticket\":\"" + userTicket + "\"}");
                return ResponseEntity.<UserDetails>builder()
                        .errcode(result.getIntValue("errcode"))
                        .errmsg(result.getString("errmsg"))
                        .data(result.toJavaObject(UserDetails.class,JSONReader.Feature.SupportSmartMatch))
                        .build();
        }

}
