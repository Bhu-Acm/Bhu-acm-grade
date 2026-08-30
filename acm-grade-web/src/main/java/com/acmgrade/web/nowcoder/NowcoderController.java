package com.acmgrade.web.nowcoder;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderContestCreateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderContestQueryRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderContestResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderContestUpdateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreCreateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreQueryRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreUpdateRequest;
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
public class NowcoderController {

    private final NowcoderService nowcoderService;
    private final PlatformSyncService platformSyncService;

    public NowcoderController(NowcoderService nowcoderService, PlatformSyncService platformSyncService) {
        this.nowcoderService = nowcoderService;
        this.platformSyncService = platformSyncService;
    }

    @GetMapping("/periods/{periodId}/contests")
    @PreAuthorize("hasAuthority('nowcoder:read')")
    public ApiResponse<ApiPageResponse<NowcoderContestResponse>> listContests(@PathVariable("periodId") Long periodId,
                                                                               @Valid @ModelAttribute NowcoderContestQueryRequest request) {
        return ApiResponse.success(nowcoderService.listContests(periodId, request));
    }

    @PostMapping("/periods/{periodId}/contests")
    @PreAuthorize("hasAuthority('nowcoder:write')")
    public ApiResponse<NowcoderContestResponse> createContest(@PathVariable("periodId") Long periodId,
                                                              @Valid @RequestBody NowcoderContestCreateRequest request) {
        return ApiResponse.success(nowcoderService.createContest(periodId, request));
    }

    @PutMapping("/contests/{id}")
    @PreAuthorize("hasAuthority('nowcoder:write')")
    public ApiResponse<NowcoderContestResponse> updateContest(@PathVariable("id") Long id,
                                                              @Valid @RequestBody NowcoderContestUpdateRequest request) {
        return ApiResponse.success(nowcoderService.updateContest(id, request));
    }

    @DeleteMapping("/contests/{id}")
    @PreAuthorize("hasAuthority('nowcoder:write')")
    public ApiResponse<Void> deleteContest(@PathVariable("id") Long id) {
        nowcoderService.deleteContest(id);
        return ApiResponse.success(null, "比赛已删除");
    }

    @GetMapping("/contests/{contestId}/scores")
    @PreAuthorize("hasAuthority('nowcoder:read')")
    public ApiResponse<ApiPageResponse<NowcoderScoreResponse>> listScores(@PathVariable("contestId") Long contestId,
                                                                          @Valid @ModelAttribute NowcoderScoreQueryRequest request) {
        return ApiResponse.success(nowcoderService.listScores(contestId, request));
    }

    @PostMapping("/contests/{contestId}/scores")
    @PreAuthorize("hasAuthority('nowcoder:write')")
    public ApiResponse<NowcoderScoreResponse> createScore(@PathVariable("contestId") Long contestId,
                                                          @Valid @RequestBody NowcoderScoreCreateRequest request) {
        return ApiResponse.success(nowcoderService.createScore(contestId, request));
    }

    @PutMapping("/nowcoder-scores/{id}")
    @PreAuthorize("hasAuthority('nowcoder:write')")
    public ApiResponse<NowcoderScoreResponse> updateScore(@PathVariable("id") Long id,
                                                          @Valid @RequestBody NowcoderScoreUpdateRequest request) {
        return ApiResponse.success(nowcoderService.updateScore(id, request));
    }

    @DeleteMapping("/nowcoder-scores/{id}")
    @PreAuthorize("hasAuthority('nowcoder:write')")
    public ApiResponse<Void> deleteScore(@PathVariable("id") Long id) {
        nowcoderService.deleteScore(id);
        return ApiResponse.success(null, "成绩已删除");
    }

    @PostMapping("/students/{studentId}/nowcoder/sync")
    @PreAuthorize("hasAuthority('sync:write')")
    public ApiResponse<PlatformSyncLogResponse> syncStudent(@PathVariable("studentId") Long studentId) {
        return ApiResponse.success(platformSyncService.syncNowcoderStudent(studentId));
    }

    @PostMapping("/periods/{periodId}/nowcoder/sync")
    @PreAuthorize("hasAuthority('sync:write')")
    public ApiResponse<PlatformSyncLogResponse> syncPeriod(@PathVariable("periodId") Long periodId) {
        return ApiResponse.success(platformSyncService.syncNowcoderPeriod(periodId));
    }
}
