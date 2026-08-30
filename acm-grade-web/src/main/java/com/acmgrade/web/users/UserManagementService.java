package com.acmgrade.web.users;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.users.dto.UserCreateRequest;
import com.acmgrade.web.users.dto.UserQueryRequest;
import com.acmgrade.web.users.dto.UserResetPasswordRequest;
import com.acmgrade.web.users.dto.UserResponse;
import com.acmgrade.web.users.dto.UserRolesUpdateRequest;
import com.acmgrade.web.users.dto.UserStatusUpdateRequest;
import com.acmgrade.web.users.dto.UserUpdateRequest;

public interface UserManagementService {

    ApiPageResponse<UserResponse> list(UserQueryRequest request);

    UserResponse get(Long id);

    UserResponse create(UserCreateRequest request);

    UserResponse update(Long id, UserUpdateRequest request);

    UserResponse changeStatus(Long id, UserStatusUpdateRequest request);

    void resetPassword(Long id, UserResetPasswordRequest request);

    UserResponse updateRoles(Long id, UserRolesUpdateRequest request);
}

