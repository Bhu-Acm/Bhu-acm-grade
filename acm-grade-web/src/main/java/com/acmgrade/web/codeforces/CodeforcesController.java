package com.acmgrade.web.codeforces;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordCreateRequest;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordQueryRequest;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordResponse;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordUpdateRequest;
import com.acmgrade.web.sync.PlatformSyncService;
import com.acmgrade.web.sync.dto.PlatformSyncLogResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CodeforcesController {

    private final CodeforcesService codeforcesService;
    private final PlatformSyncService platformSyncService;

    public CodeforcesController(CodeforcesService codeforcesService, PlatformSyncService platformSyncService) {
        this.codeforcesService = codeforcesService;
        this.platformSyncService = platformSyncService;
    }

    @GetMapping("/periods/{periodId}/codeforces")
    @PreAuthorize("hasAuthority('codeforces:read')")
    public ApiResponse<ApiPageResponse<CodeforcesRecordResponse>> listRecords(@PathVariable("periodId") Long periodId,
                                                                              @Valid @ModelAttribute CodeforcesRecordQueryRequest request) {
        return ApiResponse.success(codeforcesService.listRecords(periodId, request));
    }

    @PostMapping("/periods/{periodId}/codeforces")
    @PreAuthorize("hasAuthority('codeforces:write')")
    public ApiResponse<CodeforcesRecordResponse> createRecord(@PathVariable("periodId") Long periodId,
                                                              @Valid @RequestBody CodeforcesRecordCreateRequest request) {
        return ApiResponse.success(codeforcesService.createRecord(periodId, request));
    }

    @PutMapping("/codeforces/{id}")
    @PreAuthorize("hasAuthority('codeforces:write')")
    public ApiResponse<CodeforcesRecordResponse> updateRecord(@PathVariable("id") Long id,
                                                              @Valid @RequestBody CodeforcesRecordUpdateRequest request) {
        return ApiResponse.success(codeforcesService.updateRecord(id, request));
    }

    @DeleteMapping("/codeforces/{id}")
    @PreAuthorize("hasAuthority('codeforces:write')")
    public ApiResponse<Void> deleteRecord(@PathVariable("id") Long id) {
        codeforcesService.deleteRecord(id);
        return ApiResponse.success(null, "记录已删除");
    }

    @PostMapping("/codeforces/{id}/sync")
    @PreAuthorize("hasAuthority('sync:write')")
    public ApiResponse<PlatformSyncLogResponse> syncRecord(@PathVariable("id") Long id) {
        return ApiResponse.success(platformSyncService.syncCodeforcesRecord(id));
    }

    @PostMapping("/students/{studentId}/codeforces/sync")
    @PreAuthorize("hasAuthority('sync:write')")
    public ApiResponse<PlatformSyncLogResponse> syncStudent(@PathVariable("studentId") Long studentId) {
        return ApiResponse.success(platformSyncService.syncCodeforcesStudent(studentId));
    }

    @PostMapping("/periods/{periodId}/codeforces/sync")
    @PreAuthorize("hasAuthority('sync:write')")
    public ApiResponse<PlatformSyncLogResponse> syncPeriod(@PathVariable("periodId") Long periodId) {
        return ApiResponse.success(platformSyncService.syncCodeforcesPeriod(periodId));
    }
}
