package com.kylin.common.core.exception;

import com.kylin.common.core.beans.GlobalResultCode;

public class LoginException extends BaseException{
    public LoginException(int code, String message) {
        super(code, message);
    }

    public LoginException(String message) {
        super(GlobalResultCode.UNAUTHORIZED.getCode(), message);
    }
}
