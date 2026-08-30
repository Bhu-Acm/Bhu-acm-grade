package com.acmgrade.web.imports.dto;

import java.util.List;

public record ImportPreviewResponse(
        String previewToken,
        String type,
        int totalRows,
        int validRows,
        int invalidRows,
        List<ImportPreviewRowError> errors) {
}
