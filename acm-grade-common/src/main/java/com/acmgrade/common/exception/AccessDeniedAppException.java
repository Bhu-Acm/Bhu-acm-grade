package com.acmgrade.common.exception;

public class AccessDeniedAppException extends BusinessException {

    public AccessDeniedAppException() {
        super(ErrorCode.ACCESS_DENIED);
    }
}

