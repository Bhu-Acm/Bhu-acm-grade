package com.acmgrade.web.periods;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.periods.dto.ExamPeriodCreateRequest;
import com.acmgrade.web.periods.dto.ExamPeriodQueryRequest;
import com.acmgrade.web.periods.dto.ExamPeriodResponse;
import com.acmgrade.web.periods.dto.ExamPeriodUpdateRequest;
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
@RequestMapping("/api/periods")
public class ExamPeriodController {

    private final ExamPeriodService examPeriodService;

    public ExamPeriodController(ExamPeriodService examPeriodService) {
        this.examPeriodService = examPeriodService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('period:read')")
    public ApiResponse<ApiPageResponse<ExamPeriodResponse>> list(@Valid @ModelAttribute ExamPeriodQueryRequest request) {
        return ApiResponse.success(examPeriodService.list(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('period:read')")
    public ApiResponse<ExamPeriodResponse> get(@PathVariable("id") Long id) {
        return ApiResponse.success(examPeriodService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('period:write')")
    public ApiResponse<ExamPeriodResponse> create(@Valid @RequestBody ExamPeriodCreateRequest request) {
        return ApiResponse.success(examPeriodService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('period:write')")
    public ApiResponse<ExamPeriodResponse> update(@PathVariable("id") Long id,
                                                  @Valid @RequestBody ExamPeriodUpdateRequest request) {
        return ApiResponse.success(examPeriodService.update(id, request));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAuthority('period:write')")
    public ApiResponse<ExamPeriodResponse> close(@PathVariable("id") Long id) {
        return ApiResponse.success(examPeriodService.close(id));
    }

    @PostMapping("/{id}/reopen")
    @PreAuthorize("hasAuthority('period:write')")
    public ApiResponse<ExamPeriodResponse> reopen(@PathVariable("id") Long id) {
        return ApiResponse.success(examPeriodService.reopen(id));
    }
}
