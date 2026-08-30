package com.acmgrade.web.roles;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.roles.dto.RoleCreateRequest;
import com.acmgrade.web.roles.dto.RolePermissionsUpdateRequest;
import com.acmgrade.web.roles.dto.RoleQueryRequest;
import com.acmgrade.web.roles.dto.RoleResponse;
import com.acmgrade.web.roles.dto.RoleUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleManagementService roleManagementService;

    public RoleController(RoleManagementService roleManagementService) {
        this.roleManagementService = roleManagementService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('role:read')")
    public ApiResponse<ApiPageResponse<RoleResponse>> list(@Valid @ModelAttribute RoleQueryRequest request) {
        return ApiResponse.success(roleManagementService.list(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('role:read')")
    public ApiResponse<RoleResponse> get(@PathVariable("id") Long id) {
        return ApiResponse.success(roleManagementService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('role:write')")
    public ApiResponse<RoleResponse> create(@Valid @RequestBody RoleCreateRequest request) {
        return ApiResponse.success(roleManagementService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('role:write')")
    public ApiResponse<RoleResponse> update(@PathVariable("id") Long id, @Valid @RequestBody RoleUpdateRequest request) {
        return ApiResponse.success(roleManagementService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:write')")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        roleManagementService.delete(id);
        return ApiResponse.success(null, "角色已删除");
    }

    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('role:write')")
    public ApiResponse<RoleResponse> updatePermissions(@PathVariable("id") Long id,
                                                       @Valid @RequestBody RolePermissionsUpdateRequest request) {
        return ApiResponse.success(roleManagementService.updatePermissions(id, request));
    }
}
