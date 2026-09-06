package com.kylin.common.core.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import com.kylin.common.core.beans.GlobalResultCode;
import com.kylin.common.core.beans.ResultBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ValidationException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 异常处理器
 *
 * @author Mark sunlightcs@gmail.com
 */
@Slf4j
@RestControllerAdvice
@Order(0)
public class ExceptionHandlerAdvice {

	@ExceptionHandler(DuplicateKeyException.class)
	public ResultBean<Serializable> handleDuplicateKeyException(DuplicateKeyException e){
		log.warn(e.getMessage());
		return new ResultBean<>(GlobalResultCode.BAD_REQUEST.getCode(),"数据库中已存在该记录");
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResultBean<Serializable> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e){
		log.warn(e.getMessage());
		return new ResultBean<>(GlobalResultCode.BAD_REQUEST.getCode(),"不支持当前请求方法");
	}

	/**
	 * 认证失败处理
	 * @author wuhao
	 * @version 1.0 - 2025/8/14
	 */
	@ExceptionHandler(NotLoginException.class)
	public ResultBean<Serializable> handleNotLoginException(NotLoginException nle){
		log.warn(nle.getMessage(),nle);
		// 判断场景值，定制化异常信息
		String message = "";
        switch (nle.getType()) {
            case NotLoginException.NOT_TOKEN:
                message = "当前用户未登录";
                break;
            case NotLoginException.INVALID_TOKEN:
                message = "登录信息无效";
                break;
            case NotLoginException.TOKEN_TIMEOUT:
                message = "登录信息已过期";
                break;
            case NotLoginException.BE_REPLACED:
                message = "用户已被顶下线";
                break;
            case NotLoginException.KICK_OUT:
                message = "用户已被踢下线";
                break;
            case NotLoginException.TOKEN_FREEZE:
                message = "用户已被冻结";
                break;
            case NotLoginException.NO_PREFIX:
                message = "当前用户未登录";
                break;
            default:
                message = "当前用户未登录";
                break;
        }
		return new ResultBean<>(GlobalResultCode.UNAUTHORIZED.getCode(),message);
	}

	/**
	 * 权限不足处理
	 * @author wuhao
	 * @version 1.0 - 2025/8/14
	 */
	@ExceptionHandler(value = {NotPermissionException.class, NotRoleException.class})
	public ResultBean<Serializable> handleNotPermissionException(SaTokenException e){
		log.warn(e.getMessage(),e);
		return new ResultBean<>(GlobalResultCode.FORBIDDEN);
	}




	/**
	 * BeanValidate抛出异常
	 * Validator验证框架抛出的业务逻辑异常
	 */
	@ExceptionHandler(ValidationException.class)
	public ResultBean<Serializable> handleViolationException(ValidationException e){
		log.warn(e.getMessage(),e);
		/**String message = ((ConstraintViolationException) e).getConstraintViolations().iterator().next().getMessage();*/
		String message = e.getLocalizedMessage();
		return new ResultBean<>(GlobalResultCode.BAD_REQUEST.getCode(), message);
	}

	/**
	 * 处理请求参数格式错误 @RequestBody上使用@Valid 实体上使用@NotNull等，验证失败后抛出的异常是MethodArgumentNotValidException异常
	 * Validator验证框架抛出的业务逻辑异常
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResultBean<Serializable> handleMethodArgumentNotValidException(MethodArgumentNotValidException e){
		log.warn(e.getMessage(),e);
		List<FieldError> list = e.getBindingResult().getFieldErrors();
		List<String> message = new ArrayList<>();
		for(FieldError error: list) {
			message.add(error.getDefaultMessage());
		}
		return new ResultBean<>(GlobalResultCode.BAD_REQUEST.getCode(),
				String.format("%s:[%s]", CheckException.CHECK_INCORRECT_FORMAT, String.join(",", message)));
	}
	
	/**
	 * 处理Get请求中 使用@Valid 验证路径中请求实体校验失败后抛出的异常
	 */
	@ExceptionHandler(BindException.class)
	public ResultBean<Serializable> handleBindException(BindException e) {
		log.warn(e.getMessage(),e);
		List<FieldError> list = e.getBindingResult().getFieldErrors();
		List<String> message = new ArrayList<>();
		for(FieldError error: list) {
			message.add(error.getDefaultMessage());
		}
		return new ResultBean<>(GlobalResultCode.BAD_REQUEST.getCode(),
				String.format("%s:[%s]", CheckException.CHECK_INCORRECT_FORMAT, String.join(",", message)));
	}

	/**
	 * 校验异常处理
	 */
	@ExceptionHandler(CheckException.class)
	public ResultBean<Serializable> handleCheckException(CheckException e){
		log.warn(e.getMessage(), e);
		return new ResultBean<>(e.getCode(),e.getMessage());
	}

	/**
	 * 参数转换异常
	 * 参数中传入的String类型的字段 在接收时 该映射字段时Integer类型
	 * 当 Controller 曾 @RequestBody 接受参数时 调用接口时没有传参数时也会抛出此异常
	 */
	@ExceptionHandler({HttpMessageNotReadableException.class})
	public ResultBean<Serializable> messageExceptionHandler(HttpMessageNotReadableException e) {
		log.warn(e.getMessage());
		return new ResultBean<>(GlobalResultCode.BAD_REQUEST.getCode(),"参数转换异常，请检查参数！");
	}

	/**
	 * 系统业务异常处理（防止拦截器未拦击到的错误）
	 */
	@ExceptionHandler(ServiceException.class)
	public ResultBean<Serializable> handleServiceException(ServiceException e){
		log.warn(e.getMessage(), e);
		return new ResultBean<>(e.getCode(),e.getMessage());
	}


	/**
	 * 基于baseException捕获
	 */
	@ExceptionHandler(BaseException.class)
	public ResultBean<Serializable> handleServiceException(BaseException e){
		log.warn(e.getMessage(), e);
		return new ResultBean<>(e.getCode(),e.getMessage());
	}

	/**
	 * 其他系统级异常
	 */
	@ExceptionHandler(Exception.class)
	public ResultBean<Serializable> handleException(HttpServletRequest request,Exception e){
		log.info("系统异常请求地址：" + request.getRequestURI());
		log.warn(e.getMessage(),e);
		return new ResultBean<>(GlobalResultCode.UNKNOWN_EXCEPTION);
	}

}
