package com.acmgrade.web.users;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.users.dto.UserCreateRequest;
import com.acmgrade.web.users.dto.UserQueryRequest;
import com.acmgrade.web.users.dto.UserResetPasswordRequest;
import com.acmgrade.web.users.dto.UserResponse;
import com.acmgrade.web.users.dto.UserRolesUpdateRequest;
import com.acmgrade.web.users.dto.UserStatusUpdateRequest;
import com.acmgrade.web.users.dto.UserUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserManagementService userManagementService;

    public UserController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('user:read')")
    public ApiResponse<ApiPageResponse<UserResponse>> list(@Valid @ModelAttribute UserQueryRequest request) {
        return ApiResponse.success(userManagementService.list(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('user:read')")
    public ApiResponse<UserResponse> get(@PathVariable("id") Long id) {
        return ApiResponse.success(userManagementService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('user:write')")
    public ApiResponse<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        return ApiResponse.success(userManagementService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('user:write')")
    public ApiResponse<UserResponse> update(@PathVariable("id") Long id, @Valid @RequestBody UserUpdateRequest request) {
        return ApiResponse.success(userManagementService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('user:write')")
    public ApiResponse<UserResponse> changeStatus(@PathVariable("id") Long id,
                                                  @Valid @RequestBody UserStatusUpdateRequest request) {
        return ApiResponse.success(userManagementService.changeStatus(id, request));
    }

    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('user:write')")
    public ApiResponse<Void> resetPassword(@PathVariable("id") Long id,
                                           @Valid @RequestBody UserResetPasswordRequest request) {
        userManagementService.resetPassword(id, request);
        return ApiResponse.success(null, "密码已重置");
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('user:write')")
    public ApiResponse<UserResponse> updateRoles(@PathVariable("id") Long id,
                                                 @Valid @RequestBody UserRolesUpdateRequest request) {
        return ApiResponse.success(userManagementService.updateRoles(id, request));
    }
}
