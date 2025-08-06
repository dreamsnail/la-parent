package com.kylin.common.weixin.qy.service;

import com.kylin.common.redis.service.RedisService;
import com.kylin.common.weixin.common.config.QyProperties;
import com.kylin.common.weixin.common.exception.WechatException;
import com.kylin.common.weixin.qy.api.AuthApi;
import com.kylin.common.weixin.qy.domain.accesstoken.AccessToken;
import com.kylin.common.weixin.qy.domain.common.ResponseEntity;
import com.kylin.common.weixin.qy.domain.jsapiTicket.Ticket;
import com.kylin.common.weixin.qy.enums.QyConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * AccessToken服务
 * 
 * @author wuhao
 * @version 1.0 - 2025/5/9
 */
@Service
public class QyAccessTokenService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private QyProperties qyProperties;

    // 声明一个静态对象用于同步锁
    private static final Object lock = new Object();

    /**
     * 获取企微accessToken
     * 
     * @return
     * @author wuhao
     * @version 1.0.0 - 2025/5/9
     */
    public String getAccessToken() {
        String accessToken = redisService.getCacheObject(QyConstant.ACCESS_TOKEN_KEY);
        if (StringUtils.isBlank(accessToken)) {
            // 添加同步锁，防止多线程同时请求token导致重复调用和覆盖
            synchronized (lock) {
                // 双重检查，避免多个线程等待锁释放后重复获取token
                accessToken = redisService.getCacheObject(QyConstant.ACCESS_TOKEN_KEY);
                if (StringUtils.isBlank(accessToken)) {
                    ResponseEntity<AccessToken> accessToken1 = AuthApi.getAccessToken(qyProperties.getCorpId(),
                            qyProperties.getCorpSecret());
                    if (accessToken1.getErrcode() == 0) {
                        redisService.setCacheObject(QyConstant.ACCESS_TOKEN_KEY,
                                accessToken1.getData().getAccess_token(), accessToken1.getData().getExpires_in());
                        accessToken = accessToken1.getData().getAccess_token();
                    } else {
                        // 抛出异常
                        throw new WechatException(accessToken1.getErrcode(), accessToken1.getErrmsg());
                    }
                }
            }
        }
        return accessToken;
    }

    /**
     * 获取企业级jsapiTicket
     * @author wuhao
     * @version 1.0.0 - 2025/5/15
     */
    public String getCorpJsapiTicket() {
        String jsapiTicket = redisService.getCacheObject(QyConstant.CORP_JSAPI_TICKET_KEY);
        if (StringUtils.isBlank(jsapiTicket)) {
            synchronized (lock) {
                jsapiTicket = redisService.getCacheObject(QyConstant.CORP_JSAPI_TICKET_KEY);
                if (StringUtils.isBlank(jsapiTicket)) {
                    ResponseEntity<Ticket> jsapiTicket1 = AuthApi.getCropJsapiTicket(getAccessToken());
                    if (jsapiTicket1.getErrcode() == 0) {
                        redisService.setCacheObject(QyConstant.CORP_JSAPI_TICKET_KEY,
                                jsapiTicket1.getData().getTicket(), jsapiTicket1.getData().getExpiresIn());
                        jsapiTicket = jsapiTicket1.getData().getTicket();
                    } else {
                        throw new WechatException(jsapiTicket1.getErrcode(), jsapiTicket1.getErrmsg());
                    }
                }
            }
        }
        return jsapiTicket;
    }

    /**
     * 获取应用级jsapiTicket
     * @return
     * @author wuhao
     * @version 1.0.0 - 2025/5/15
     */
    public String getAgentJsapiTicket() {
        String jsapiTicket = redisService.getCacheObject(QyConstant.AGENT_JSAPI_TICKET_TYPE);
        if (StringUtils.isBlank(jsapiTicket)) {
            synchronized (lock) {
                jsapiTicket = redisService.getCacheObject(QyConstant.AGENT_JSAPI_TICKET_TYPE);
                if (StringUtils.isBlank(jsapiTicket)) {
                    ResponseEntity<Ticket> jsapiTicket1 = AuthApi.getAgentJsapiTicket(getAccessToken());
                    if (jsapiTicket1.getErrcode() == 0) {
                        redisService.setCacheObject(QyConstant.AGENT_JSAPI_TICKET_TYPE,
                                jsapiTicket1.getData().getTicket(), jsapiTicket1.getData().getExpiresIn());
                        jsapiTicket = jsapiTicket1.getData().getTicket();
                    } else {
                        throw new WechatException(jsapiTicket1.getErrcode(), jsapiTicket1.getErrmsg());
                    }
                }
            }
        }
        return jsapiTicket;
    }

}
