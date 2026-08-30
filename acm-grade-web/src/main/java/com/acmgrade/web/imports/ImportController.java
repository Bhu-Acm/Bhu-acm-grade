package com.acmgrade.web.imports;

import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.imports.dto.ImportConfirmRequest;
import com.acmgrade.web.imports.dto.ImportConfirmResponse;
import com.acmgrade.web.imports.dto.ImportPreviewResponse;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/imports")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/{type}/preview")
    @PreAuthorize("hasAuthority('import:write')")
    public ApiResponse<ImportPreviewResponse> preview(@org.springframework.web.bind.annotation.PathVariable("type") String type,
                                                      @RequestParam("file") MultipartFile file) {
        return ApiResponse.success(importService.preview(type, file));
    }

    @PostMapping("/{type}/confirm")
    @PreAuthorize("hasAuthority('import:write')")
    public ApiResponse<ImportConfirmResponse> confirm(@org.springframework.web.bind.annotation.PathVariable("type") String type,
                                                      @Valid @RequestBody ImportConfirmRequest request) {
        return ApiResponse.success(importService.confirm(type, request.previewToken()));
    }

    @GetMapping("/templates/{type}")
    @PreAuthorize("hasAuthority('import:write')")
    public ResponseEntity<byte[]> template(@org.springframework.web.bind.annotation.PathVariable("type") String type) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.attachment().filename(importService.fileName(type)).build());
        return ResponseEntity.ok().headers(headers).body(importService.template(type));
    }
}
