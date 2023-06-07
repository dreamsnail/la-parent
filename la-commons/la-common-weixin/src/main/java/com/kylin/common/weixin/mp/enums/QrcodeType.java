package com.kylin.common.weixin.mp.enums;

/**
 * 二维码类型
 * @author wuhao
 * @version 1.0 - 2023/6/5
 */
public enum QrcodeType {
    /** 临时的整型参数值 */
    QR_SCENE,
    /** 临时的字符串参数值 */
    QR_STR_SCENE,
    /** 永久的整型参数值 */
    QR_LIMIT_SCENE,
    /** 永久的字符串参数值 */
    QR_LIMIT_STR_SCENE
}
