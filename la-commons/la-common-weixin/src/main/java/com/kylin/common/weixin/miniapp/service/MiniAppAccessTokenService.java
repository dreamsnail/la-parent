package com.kylin.common.weixin.miniapp.service;

import com.kylin.common.redis.service.RedisService;
import com.kylin.common.weixin.common.config.MiniAppProperties;
import com.kylin.common.weixin.common.exception.WechatException;
import com.kylin.common.weixin.miniapp.api.AccessTokenApi;
import com.kylin.common.weixin.miniapp.domain.AccessToken;
import com.kylin.common.weixin.miniapp.domain.common.ResponseEntity;
import com.kylin.common.weixin.miniapp.util.MiniAppConstant;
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
public class MiniAppAccessTokenService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private MiniAppProperties miniAppProperties;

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
        String accessToken = redisService.getCacheObject(MiniAppConstant.ACCESS_TOKEN_KEY);
        if (StringUtils.isBlank(accessToken)) {
            // 添加同步锁，防止多线程同时请求token导致重复调用和覆盖
            synchronized (lock) {
                // 双重检查，避免多个线程等待锁释放后重复获取token
                accessToken = redisService.getCacheObject(MiniAppConstant.ACCESS_TOKEN_KEY);
                if (StringUtils.isBlank(accessToken)) {
                    ResponseEntity<AccessToken> accessToken1 = AccessTokenApi.getAccessToken(miniAppProperties.getAppId(),miniAppProperties.getAppSecret());
                    if (accessToken1.getErrcode() == 0) {
                        redisService.setCacheObject(MiniAppConstant.ACCESS_TOKEN_KEY,
                                accessToken1.getData().getAccessToken(), accessToken1.getData().getExpiresIn());
                        accessToken = accessToken1.getData().getAccessToken();
                    } else {
                        // 抛出异常
                        throw new WechatException(accessToken1.getErrcode(), accessToken1.getErrmsg());
                    }
                }
            }
        }
        return accessToken;
    }
}
