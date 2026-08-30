package com.acmgrade.web.permissions;

import com.acmgrade.common.api.ApiResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    private final PermissionQueryService permissionQueryService;

    public PermissionController(PermissionQueryService permissionQueryService) {
        this.permissionQueryService = permissionQueryService;
    }

    @GetMapping
    public ApiResponse<List<PermissionQueryService.PermissionResponse>> list() {
        return ApiResponse.success(permissionQueryService.listPermissions());
    }
}
