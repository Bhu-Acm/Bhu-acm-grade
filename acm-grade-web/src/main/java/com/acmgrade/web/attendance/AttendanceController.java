package com.acmgrade.web.attendance;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.attendance.dto.AttendanceCreateRequest;
import com.acmgrade.web.attendance.dto.AttendanceQueryRequest;
import com.acmgrade.web.attendance.dto.AttendanceResponse;
import com.acmgrade.web.attendance.dto.AttendanceUpdateRequest;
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
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/periods/{periodId}/attendance")
    @PreAuthorize("hasAuthority('attendance:read')")
    public ApiResponse<ApiPageResponse<AttendanceResponse>> list(@PathVariable("periodId") Long periodId,
                                                                  @Valid @ModelAttribute AttendanceQueryRequest request) {
        return ApiResponse.success(attendanceService.list(periodId, request));
    }

    @PostMapping("/periods/{periodId}/attendance")
    @PreAuthorize("hasAuthority('attendance:write')")
    public ApiResponse<AttendanceResponse> create(@PathVariable("periodId") Long periodId,
                                                  @Valid @RequestBody AttendanceCreateRequest request) {
        return ApiResponse.success(attendanceService.create(periodId, request));
    }

    @PutMapping("/attendance/{id}")
    @PreAuthorize("hasAuthority('attendance:write')")
    public ApiResponse<AttendanceResponse> update(@PathVariable("id") Long id,
                                                  @Valid @RequestBody AttendanceUpdateRequest request) {
        return ApiResponse.success(attendanceService.update(id, request));
    }

    @DeleteMapping("/attendance/{id}")
    @PreAuthorize("hasAuthority('attendance:write')")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        attendanceService.delete(id);
        return ApiResponse.success(null, "考勤记录已删除");
    }
}
