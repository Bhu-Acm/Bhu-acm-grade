package com.acmgrade.common.exception;

public class AuthenticationRequiredException extends BusinessException {

    public AuthenticationRequiredException() {
        super(ErrorCode.AUTHENTICATION_REQUIRED);
    }
}

