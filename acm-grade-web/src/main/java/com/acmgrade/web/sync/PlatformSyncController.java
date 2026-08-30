package com.acmgrade.web.sync;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.sync.dto.PlatformSyncLogQueryRequest;
import com.acmgrade.web.sync.dto.PlatformSyncLogResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform-sync")
public class PlatformSyncController {

    private final PlatformSyncLogService logService;
    private final PlatformSyncService syncService;

    public PlatformSyncController(PlatformSyncLogService logService, PlatformSyncService syncService) {
        this.logService = logService;
        this.syncService = syncService;
    }

    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('sync:write')")
    public ApiResponse<ApiPageResponse<PlatformSyncLogResponse>> list(@Valid @ModelAttribute PlatformSyncLogQueryRequest request) {
        return ApiResponse.success(logService.list(request));
    }

    @PostMapping("/{logId}/retry")
    @PreAuthorize("hasAuthority('sync:write')")
    public ApiResponse<PlatformSyncLogResponse> retry(@PathVariable("logId") Long logId) {
        return ApiResponse.success(syncService.retry(logId));
    }
}
