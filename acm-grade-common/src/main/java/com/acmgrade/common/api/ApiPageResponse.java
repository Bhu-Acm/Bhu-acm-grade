package com.acmgrade.common.api;

import java.util.List;

public record ApiPageResponse<T>(
        List<T> content,
        long page,
        long size,
        long totalElements,
        long totalPages) {
}

