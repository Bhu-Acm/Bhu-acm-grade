package com.acmgrade.web.imports.dto;

public record ImportConfirmResponse(
        int importedCount,
        int updatedCount,
        int skippedCount) {
}
