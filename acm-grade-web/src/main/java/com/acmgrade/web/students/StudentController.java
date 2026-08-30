package com.acmgrade.web.students;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.students.dto.StudentCreateRequest;
import com.acmgrade.web.students.dto.StudentPlatformProfileResponse;
import com.acmgrade.web.students.dto.StudentPlatformProfileUpdateRequest;
import com.acmgrade.web.students.dto.StudentQueryRequest;
import com.acmgrade.web.students.dto.StudentResponse;
import com.acmgrade.web.students.dto.StudentUpdateRequest;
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
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('student:read')")
    public ApiResponse<ApiPageResponse<StudentResponse>> list(@Valid @ModelAttribute StudentQueryRequest request) {
        return ApiResponse.success(studentService.list(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('student:read')")
    public ApiResponse<StudentResponse> get(@PathVariable("id") Long id) {
        return ApiResponse.success(studentService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('student:write')")
    public ApiResponse<StudentResponse> create(@Valid @RequestBody StudentCreateRequest request) {
        return ApiResponse.success(studentService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('student:write')")
    public ApiResponse<StudentResponse> update(@PathVariable("id") Long id,
                                               @Valid @RequestBody StudentUpdateRequest request) {
        return ApiResponse.success(studentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('student:write')")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        studentService.delete(id);
        return ApiResponse.success(null, "学生已停用");
    }

    @GetMapping("/{id}/platform-profiles")
    @PreAuthorize("hasAuthority('student:read')")
    public ApiResponse<StudentPlatformProfileResponse> getPlatformProfiles(@PathVariable("id") Long id) {
        return ApiResponse.success(studentService.getPlatformProfiles(id));
    }

    @PutMapping("/{id}/platform-profiles")
    @PreAuthorize("hasAuthority('student:write')")
    public ApiResponse<StudentPlatformProfileResponse> updatePlatformProfiles(
            @PathVariable("id") Long id,
            @Valid @RequestBody StudentPlatformProfileUpdateRequest request) {
        return ApiResponse.success(studentService.updatePlatformProfiles(id, request));
    }
}
