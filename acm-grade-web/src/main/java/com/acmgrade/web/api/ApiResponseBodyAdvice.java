package com.acmgrade.web.api;

import com.acmgrade.common.api.ApiErrorResponse;
import com.acmgrade.common.api.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@Order(Ordered.LOWEST_PRECEDENCE)
@org.springframework.web.bind.annotation.ControllerAdvice(annotations = RestController.class)
public class ApiResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body == null
                || body instanceof ApiResponse<?>
                || body instanceof ApiErrorResponse
                || body instanceof byte[]
                || body instanceof String) {
            return body;
        }
        return ApiResponse.success(body);
    }
}

