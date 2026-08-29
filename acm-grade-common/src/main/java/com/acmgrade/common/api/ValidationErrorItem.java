package com.acmgrade.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidationErrorItem(
        String field,
        Object rejectedValue,
        String message) {
}

