package com.kylin.common.weixin.miniapp.domain.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 返回对象基础类
 * @author wuhao
 * @version 1.0 - 2025/5/8
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseEntity<T> {
    /** 错误码 */
    private int errcode;
    /** 错误信息 */
    private String errmsg;
    /** 业务对象 */
    private T data;

//    public ResponseEntity() {
//    }
//
//    public ResponseEntity(JSONObject jsonObject) {
//        errcode = jsonObject.getIntValue("errcode");
//        errmsg = jsonObject.getString("errmsg");
//        jsonObject.remove("errcode");
//        jsonObject.remove("errmsg");
//
//    }
//
//    public ResponseEntity toResponseEntity(JSONObject jsonObject) {
//        errcode = jsonObject.getIntValue("errcode");
//        errmsg = jsonObject.getString("errmsg");
//
//
//        // 判断T是list还是普通对象
//
//    }
}
