
package com.kylin.common.core.beans;

import com.alibaba.fastjson2.annotation.JSONField;
import com.kylin.common.core.annotation.JSONSerialized;
import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;

/**
 * 接口通用返回对象
 *
 * @author wuhao
 * @version 1.0 - 2019-02-11
 */
@Data
public class ResultBean<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 返回码，0 表示成功，其他值见 GlobalResultCode 或各模块自定义的 ResultCode
     *
     * @mock 0
     */
    @JSONField(ordinal = 1)
    private int code = GlobalResultCode.SUCCESS.getCode();

    /**
     * 返回信息，出错时为错误原因
     *
     * @mock 成功
     */
    @JSONField(ordinal = 2)
    private String msg = GlobalResultCode.SUCCESS.getMsg();

    /**
     * 返回数据
     */
    @JSONField(ordinal = 3)
    private T data;

    /**
     * 序列化字段过滤配置，框架内部使用
     *
     * @ignore
     */
    @JSONField( serialize = false)
    private transient JSONSerialized[] jsonSerialized;

    /**
     * 临时附加字段，框架内部使用
     *
     * @ignore
     */
    @JSONField(serialize = false)
    private transient HashMap<String, Object> resultMap = new HashMap<>();


    public ResultBean() {
        super();
    }

    public ResultBean(int code, String msg){
        this.code = code;
        this.msg = msg;
    }

    public ResultBean(int code, String msg, T data){
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public ResultBean(ResultCode resultCode) {
        this.code = resultCode.getCode();
        this.msg = resultCode.getMsg();
    }

    /**
     * 成功
     */
    public static <T> ResultBean<T> onSuccess(){
        return onSuccess(null);
    }

    /**
     * 成功
     * @param data 业务对象
     */
    public static <T> ResultBean<T> onSuccess(T data){
        ResultBean<T> result = new ResultBean<>(GlobalResultCode.SUCCESS);
        result.setData(data);
        return result;
    }

    /**
     * 输出键值对象
     */
    public ResultBean<T> put(String key, Object value) {
        this.getResultMap().put(key, value);
        this.setData((T) this.resultMap);
        return this;
    }

    /**
     * 操作失败
     * @param msg 错误消息
     */
    public static <T> ResultBean<T> onFail(String msg){
        return new ResultBean<>(GlobalResultCode.FAIL.getCode(), msg);
    }

    /**
     * 异常错误
     * @param resultCode 异常错误
     */
    public static <T> ResultBean<T> onError(ResultCode resultCode){
        return new ResultBean<>(resultCode.getCode(), resultCode.getMsg());
    }
}
