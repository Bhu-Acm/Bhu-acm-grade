package com.acmgrade.web.periods;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.periods.dto.ExamPeriodCreateRequest;
import com.acmgrade.web.periods.dto.ExamPeriodQueryRequest;
import com.acmgrade.web.periods.dto.ExamPeriodResponse;
import com.acmgrade.web.periods.dto.ExamPeriodUpdateRequest;

public interface ExamPeriodService {

    ApiPageResponse<ExamPeriodResponse> list(ExamPeriodQueryRequest request);

    ExamPeriodResponse get(Long id);

    ExamPeriodResponse create(ExamPeriodCreateRequest request);

    ExamPeriodResponse update(Long id, ExamPeriodUpdateRequest request);

    ExamPeriodResponse close(Long id);

    ExamPeriodResponse reopen(Long id);
}
