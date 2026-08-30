package com.acmgrade.web.api;

import com.acmgrade.common.api.ApiErrorResponse;
import com.acmgrade.common.api.ValidationErrorItem;
import com.acmgrade.common.exception.AccessDeniedAppException;
import com.acmgrade.common.exception.AuthenticationFailedException;
import com.acmgrade.common.exception.AuthenticationRequiredException;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.common.exception.TokenExpiredAppException;
import com.acmgrade.common.exception.TokenInvalidAppException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Objects;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                         HttpServletRequest request) {
        List<ValidationErrorItem> items = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ValidationErrorItem(error.getField(), error.getRejectedValue(), error.getDefaultMessage()))
                .toList();
        return error(ErrorCode.VALIDATION_ERROR, "参数校验失败", items, request, ex);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiErrorResponse> handleBindException(BindException ex, HttpServletRequest request) {
        List<ValidationErrorItem> items = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ValidationErrorItem(error.getField(), error.getRejectedValue(), error.getDefaultMessage()))
                .toList();
        return error(ErrorCode.VALIDATION_ERROR, "参数校验失败", items, request, ex);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                         HttpServletRequest request) {
        return error(ErrorCode.REQUEST_BODY_INVALID, "请求体格式错误", null, request, ex);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(BusinessException ex,
                                                                     HttpServletRequest request) {
        ErrorCode errorCode = ex.getErrorCode();
        return error(errorCode, ex.getMessage(), null, request, ex);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(AuthenticationException ex,
                                                                          HttpServletRequest request) {
        return error(ErrorCode.AUTHENTICATION_FAILED, ex.getMessage(), null, request, ex);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDeniedException(AccessDeniedException ex,
                                                                        HttpServletRequest request) {
        return error(ErrorCode.ACCESS_DENIED, ErrorCode.ACCESS_DENIED.message(), null, request, ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnknownException(Exception ex, HttpServletRequest request) {
        return error(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.message(), null, request, ex);
    }

    private ResponseEntity<ApiErrorResponse> error(ErrorCode code, String message, Object data,
                                                    HttpServletRequest request, Exception ex) {
        logException(code, message, request, ex);
        return ResponseEntity.status(code.statusCode()).body(ApiErrorResponse.of(code, message, data));
    }

    private void logException(ErrorCode code, String message, HttpServletRequest request, Exception ex) {
        String requestId = MDC.get("requestId");
        String method = request.getMethod();
        String path = request.getRequestURI();
        String user = Objects.toString(MDC.get("username"), "-");
        if (code.statusCode() >= 500) {
            org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class)
                    .error("requestId={} user={} method={} path={} code={} message={}",
                            requestId, user, method, path, code.code(), message, ex);
        } else {
            org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class)
                    .warn("requestId={} user={} method={} path={} code={} message={}",
                            requestId, user, method, path, code.code(), message);
        }
    }
}
