package com.acmgrade.common.exception;

public class UserDisabledException extends BusinessException {

    public UserDisabledException() {
        super(ErrorCode.USER_DISABLED);
    }
}

