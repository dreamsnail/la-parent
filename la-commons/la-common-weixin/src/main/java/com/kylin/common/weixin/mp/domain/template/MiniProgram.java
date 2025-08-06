package com.kylin.common.weixin.mp.domain.template;

/**
 * 跳转小程序数据
 *
 * @author zxl
 * @version 1.0 - 2019\5\6 0006
 */

public class MiniProgram {
    private String appid;
    private String pagepath;

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getPagepath() {
        return pagepath;
    }

    public void setPagepath(String pagepath) {
        this.pagepath = pagepath;
    }
}
