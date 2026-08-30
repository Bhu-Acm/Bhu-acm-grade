package com.acmgrade.common.exception;

public class TokenInvalidAppException extends BusinessException {

    public TokenInvalidAppException() {
        super(ErrorCode.TOKEN_INVALID);
    }
}

