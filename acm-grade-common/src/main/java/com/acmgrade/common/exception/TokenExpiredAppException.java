package com.acmgrade.common.exception;

public class TokenExpiredAppException extends BusinessException {

    public TokenExpiredAppException() {
        super(ErrorCode.TOKEN_EXPIRED);
    }
}

