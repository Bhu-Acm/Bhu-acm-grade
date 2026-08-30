package com.acmgrade.common.api;

public record ValidationErrorItem(
        String field,
        Object rejectedValue,
        String message) {
}
