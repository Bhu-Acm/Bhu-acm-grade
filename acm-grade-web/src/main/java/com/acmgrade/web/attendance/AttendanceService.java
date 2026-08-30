package com.acmgrade.web.attendance;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.attendance.dto.AttendanceCreateRequest;
import com.acmgrade.web.attendance.dto.AttendanceQueryRequest;
import com.acmgrade.web.attendance.dto.AttendanceResponse;
import com.acmgrade.web.attendance.dto.AttendanceUpdateRequest;

public interface AttendanceService {

    ApiPageResponse<AttendanceResponse> list(Long periodId, AttendanceQueryRequest request);

    AttendanceResponse create(Long periodId, AttendanceCreateRequest request);

    AttendanceResponse update(Long id, AttendanceUpdateRequest request);

    void delete(Long id);
}
