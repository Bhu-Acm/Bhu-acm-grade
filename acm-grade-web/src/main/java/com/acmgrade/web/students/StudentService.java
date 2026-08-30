package com.acmgrade.web.students;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.students.dto.StudentCreateRequest;
import com.acmgrade.web.students.dto.StudentPlatformProfileResponse;
import com.acmgrade.web.students.dto.StudentPlatformProfileUpdateRequest;
import com.acmgrade.web.students.dto.StudentQueryRequest;
import com.acmgrade.web.students.dto.StudentResponse;
import com.acmgrade.web.students.dto.StudentUpdateRequest;

public interface StudentService {

    ApiPageResponse<StudentResponse> list(StudentQueryRequest request);

    StudentResponse get(Long id);

    StudentResponse create(StudentCreateRequest request);

    StudentResponse update(Long id, StudentUpdateRequest request);

    void delete(Long id);

    StudentPlatformProfileResponse getPlatformProfiles(Long id);

    StudentPlatformProfileResponse updatePlatformProfiles(Long id, StudentPlatformProfileUpdateRequest request);
}
