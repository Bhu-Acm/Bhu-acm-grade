package com.acmgrade.web.permissions;

import com.acmgrade.infra.persistence.repository.PermissionRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PermissionQueryService {

    private final PermissionRepository permissionRepository;

    public PermissionQueryService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @PreAuthorize("hasAuthority('permission:read')")
    @Transactional(readOnly = true)
    public List<PermissionResponse> listPermissions() {
        return permissionRepository.findAll().stream()
                .sorted(Comparator.comparing(
                                com.acmgrade.infra.persistence.entity.PermissionEntity::getModuleName,
                                Comparator.nullsLast(String::compareTo))
                        .thenComparing(com.acmgrade.infra.persistence.entity.PermissionEntity::getCode))
                .map(permission -> new PermissionResponse(
                        permission.getId(),
                        permission.getCode(),
                        permission.getName(),
                        permission.getModuleName(),
                        permission.getDescription(),
                        permission.isEnabled()))
                .toList();
    }

    public record PermissionResponse(
            Long id,
            String code,
            String name,
            String moduleName,
            String description,
            boolean enabled) {
    }
}
