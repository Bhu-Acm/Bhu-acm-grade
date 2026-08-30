package com.acmgrade.web.scoring;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.scoring.dto.ScoreCalculationResponse;
import com.acmgrade.web.scoring.dto.ScoreSnapshotResponse;
import com.acmgrade.web.scoring.dto.ScoreTrendPoint;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/periods/{periodId}/scores")
public class ScoreController {

    private final ScoreSnapshotService scoreSnapshotService;

    public ScoreController(ScoreSnapshotService scoreSnapshotService) {
        this.scoreSnapshotService = scoreSnapshotService;
    }

    @PostMapping("/calculate")
    @PreAuthorize("hasAuthority('score:write')")
    public ApiResponse<ScoreCalculationResponse> calculate(@PathVariable("periodId") Long periodId,
                                                           @RequestParam(value = "ruleVersionId", required = false) Long ruleVersionId) {
        return ApiResponse.success(scoreSnapshotService.calculate(periodId, ruleVersionId));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('score:read')")
    public ApiResponse<ApiPageResponse<ScoreSnapshotResponse>> list(@PathVariable("periodId") Long periodId) {
        return ApiResponse.success(scoreSnapshotService.list(periodId));
    }

    @GetMapping("/{studentId}")
    @PreAuthorize("hasAuthority('score:read')")
    public ApiResponse<ScoreSnapshotResponse> get(@PathVariable("periodId") Long periodId,
                                                  @PathVariable("studentId") Long studentId) {
        return ApiResponse.success(scoreSnapshotService.get(periodId, studentId));
    }

    @GetMapping("/{studentId}/trend")
    @PreAuthorize("hasAuthority('score:read')")
    public ApiResponse<java.util.List<ScoreTrendPoint>> trend(@PathVariable("periodId") Long periodId,
                                                              @PathVariable("studentId") Long studentId) {
        return ApiResponse.success(scoreSnapshotService.trend(periodId, studentId));
    }

    @GetMapping("/export")
    @PreAuthorize("hasAuthority('score:read')")
    public ResponseEntity<byte[]> export(@PathVariable("periodId") Long periodId) {
        ApiPageResponse<ScoreSnapshotResponse> page = scoreSnapshotService.list(periodId);
        StringBuilder csv = new StringBuilder("studentId,attendanceScore,nowcoderScore,codeforcesScore,totalScore,level,rank,status\n");
        for (ScoreSnapshotResponse snapshot : page.content()) {
            csv.append(snapshot.studentId()).append(',')
                    .append(snapshot.attendanceScore()).append(',')
                    .append(snapshot.nowcoderScore()).append(',')
                    .append(snapshot.codeforcesScore()).append(',')
                    .append(snapshot.totalScore()).append(',')
                    .append(snapshot.level()).append(',')
                    .append(snapshot.rank()).append(',')
                    .append(snapshot.status()).append('\n');
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDisposition(ContentDisposition.attachment().filename("scores-" + periodId + ".csv").build());
        return ResponseEntity.ok().headers(headers).body(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
