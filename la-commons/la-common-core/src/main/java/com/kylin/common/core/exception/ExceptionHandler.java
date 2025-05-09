package com.kylin.common.core.exception;

import com.kylin.common.core.beans.GlobalResultCode;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.core.beans.ResultCode;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.ValidationException;

/**
 * 异常处理器
 *
 * @author wuhao
 * @version 1.0 - 2020-03-15
 */
public class ExceptionHandler {
    private static Logger logger = LoggerFactory.getLogger(ExceptionHandler.class);

    /**
     * 异常处理器
     */
    public static ResultBean handlerException(ProceedingJoinPoint pjp, Throwable e) {
        ResultBean result = new ResultBean();
        int code = 500;
        String msg = e.getMessage();
        // 校验异常
        if (e instanceof CheckException) {
            code = GlobalResultCode.BAD_REQUEST.getCode();
        }
        // 校验异常
        else if (e instanceof ValidationException) {
            // 参数格式校验
            code = GlobalResultCode.BAD_REQUEST.getCode();
            msg = e.getLocalizedMessage() == null ? GlobalResultCode.BAD_REQUEST.getMsg() : e.getMessage();
        }
        // 授权相关异常
//        else if (e instanceof AuthException) {
//            code = ResultCode.UNAUTHORIZED.getCode();
//        }
        //接口超时异常
//        else if (e instanceof TimeoutException) {
//            code = ((TimeoutException) e).getCode();
//            msg = e.getMessage();
//        }
        // 统一服务异常
//        else if (e instanceof ServiceException) {
//            code = ObjectUtils.isNotEmpty(((ServiceException) e).getCode()) ? ((ServiceException) e).getCode() : ResultCode.SERVICE_EXCEPTION.getCode();
//            msg = StringUtils.isNotBlank(e.getMessage()) ? e.getMessage() : ResultCode.SERVICE_EXCEPTION.getMsg();
//        // openFeign调用抛出异常处理
//        } else if (e instanceof AssertionError) {
//            Throwable cause = e.getCause();
//            if (cause instanceof ServiceException) {
//                code = ObjectUtils.isNotEmpty(((ServiceException) cause).getCode()) ? ((ServiceException) cause).getCode() : ResultCode.SERVICE_EXCEPTION.getCode();
//                msg = StringUtils.isNotBlank(cause.getMessage()) ? cause.getMessage() : ResultCode.SERVICE_EXCEPTION.getMsg();
//            }else {
//                logger.error(pjp.getSignature() + " error ", e);
//                code = ResultCode.UNKNOWN_EXCEPTION.getCode();
//                msg = ResultCode.UNKNOWN_EXCEPTION.getMsg();
//            }
//        } else {
//            logger.error(pjp.getSignature() + " error ", e);
//            //TODO 未知的异常，应该格外注意，可以发送邮件通知等
//            code = ResultCode.UNKNOWN_EXCEPTION.getCode();
//            msg = ResultCode.UNKNOWN_EXCEPTION.getMsg();
//        }

        result.setCode(code);
        result.setMsg(msg);
        /// 已知异常
//        if (e instanceof ServiceException) {
//            if(((ServiceException) e).getCode() != 0){
//                result.setCode(((ServiceException) e).getCode());
//                result.setMsg(e.toString());
//            }else {
//                result.setCode(ResultCode.SERVICE_EXCEPTION.getCode());
//                result.setMsg(e.getLocalizedMessage());
//            }
//        } else if (e instanceof CheckException) {
//            // 非空校验
//            result.setMsg(e.getMessage() == null ? ResultCode.NOT_NULL.getMsg(): e.getMessage());
//            result.setCode(ResultCode.NOT_NULL.getCode());
//        } else if( e instanceof ValidationException){
//            // 参数格式校验
//            result.setCode(ResultCode.CHECK_ERROR.getCode());
//            result.setMsg(e.getLocalizedMessage() == null ? ResultCode.CHECK_ERROR.getMsg(): e.getMessage());
//        } else if ( e instanceof AuthException) {
//            if (((AuthException) e).getCode() != 0) {
//                result.setCode(((AuthException) e).getCode());
//                result.setMsg(e.getMessage());
//            } else {
//                result.setCode(ResultCode.ACCOUNT_ERROR.getCode());
//            }
//        }

        return result;
    }
}
