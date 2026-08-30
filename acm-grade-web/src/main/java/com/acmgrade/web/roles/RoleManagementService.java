package com.acmgrade.web.roles;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.roles.dto.RoleCreateRequest;
import com.acmgrade.web.roles.dto.RolePermissionsUpdateRequest;
import com.acmgrade.web.roles.dto.RoleQueryRequest;
import com.acmgrade.web.roles.dto.RoleResponse;
import com.acmgrade.web.roles.dto.RoleUpdateRequest;

public interface RoleManagementService {

    ApiPageResponse<RoleResponse> list(RoleQueryRequest request);

    RoleResponse get(Long id);

    RoleResponse create(RoleCreateRequest request);

    RoleResponse update(Long id, RoleUpdateRequest request);

    void delete(Long id);

    RoleResponse updatePermissions(Long id, RolePermissionsUpdateRequest request);
}

