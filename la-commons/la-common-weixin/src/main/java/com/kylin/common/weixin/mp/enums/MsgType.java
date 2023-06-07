package com.kylin.common.weixin.mp.enums;

/**
 * 微信消息类型
 * @author wuhao
 * @version 1.0 - 2023/6/5
 */
public enum MsgType {
    text,
    image,
    voice,
    video,
    shortvideo,
    location,
    link,
    /** 事件 */
    event
}
