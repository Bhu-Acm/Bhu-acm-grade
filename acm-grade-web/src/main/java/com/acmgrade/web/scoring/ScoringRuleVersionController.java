package com.acmgrade.web.scoring;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.scoring.dto.ScoreCalculationResponse;
import com.acmgrade.web.scoring.dto.ScoringRulePreviewRequest;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionCreateRequest;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionResponse;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scoring-rules")
public class ScoringRuleVersionController {

    private final ScoringRuleVersionService service;

    public ScoringRuleVersionController(ScoringRuleVersionService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('rule:read')")
    public ApiResponse<ApiPageResponse<ScoringRuleVersionResponse>> list() {
        return ApiResponse.success(service.list());
    }

    @PostMapping("/draft")
    @PreAuthorize("hasAuthority('rule:write')")
    public ApiResponse<ScoringRuleVersionResponse> draft(@Valid @RequestBody ScoringRuleVersionCreateRequest request) {
        return ApiResponse.success(service.createDraft(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('rule:read')")
    public ApiResponse<ScoringRuleVersionResponse> get(@PathVariable("id") Long id) {
        return ApiResponse.success(service.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('rule:write')")
    public ApiResponse<ScoringRuleVersionResponse> update(@PathVariable("id") Long id,
                                                          @Valid @RequestBody ScoringRuleVersionUpdateRequest request) {
        return ApiResponse.success(service.update(id, request));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAuthority('rule:write')")
    public ApiResponse<ScoringRuleVersionResponse> publish(@PathVariable("id") Long id) {
        return ApiResponse.success(service.publish(id));
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAuthority('rule:write')")
    public ApiResponse<ScoringRuleVersionResponse> archive(@PathVariable("id") Long id) {
        return ApiResponse.success(service.archive(id));
    }

    @PostMapping("/{id}/preview")
    @PreAuthorize("hasAuthority('rule:read')")
    public ApiResponse<ScoreCalculationResponse> preview(@PathVariable("id") Long id,
                                                         @Valid @RequestBody ScoringRulePreviewRequest request) {
        return ApiResponse.success(service.preview(id, request));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAuthority('rule:read')")
    public ApiResponse<ApiPageResponse<ScoringRuleVersionResponse>> history(@PathVariable("id") Long id) {
        return ApiResponse.success(service.history(id));
    }
}
