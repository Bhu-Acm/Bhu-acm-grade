package com.acmgrade.web.roles;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.infra.persistence.entity.PermissionEntity;
import com.acmgrade.infra.persistence.entity.RoleEntity;
import com.acmgrade.infra.persistence.repository.PermissionRepository;
import com.acmgrade.infra.persistence.repository.RoleRepository;
import com.acmgrade.infra.persistence.repository.UserRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.roles.dto.RoleCreateRequest;
import com.acmgrade.web.roles.dto.RolePermissionsUpdateRequest;
import com.acmgrade.web.roles.dto.RoleQueryRequest;
import com.acmgrade.web.roles.dto.RoleResponse;
import com.acmgrade.web.roles.dto.RoleUpdateRequest;
import jakarta.persistence.criteria.JoinType;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleManagementServiceImpl implements RoleManagementService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public RoleManagementServiceImpl(RoleRepository roleRepository,
                                     PermissionRepository permissionRepository,
                                     UserRepository userRepository,
                                     AuditLogService auditLogService) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @PreAuthorize("hasAuthority('role:read')")
    @Transactional(readOnly = true)
    public ApiPageResponse<RoleResponse> list(RoleQueryRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size());
        Specification<RoleEntity> spec = keywordSpec(request.keyword());
        var page = roleRepository.findAll(spec, pageable);
        return new ApiPageResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    @PreAuthorize("hasAuthority('role:read')")
    @Transactional(readOnly = true)
    public RoleResponse get(Long id) {
        return toResponse(findRole(id));
    }

    @Override
    @PreAuthorize("hasAuthority('role:write')")
    @Transactional
    public RoleResponse create(RoleCreateRequest request) {
        if (roleRepository.existsByCode(request.code())) {
            throw new BusinessException(ErrorCode.ROLE_ALREADY_EXISTS);
        }
        RoleEntity role = new RoleEntity();
        role.setCode(request.code());
        role.setName(request.name());
        role.setDescription(request.description());
        role.setEnabled(request.enabled());
        role.setPermissions(resolvePermissions(request.permissionCodes()));
        RoleEntity saved = roleRepository.save(role);
        auditLogService.record("ROLE_CREATE", "roles", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @PreAuthorize("hasAuthority('role:write')")
    @Transactional
    public RoleResponse update(Long id, RoleUpdateRequest request) {
        RoleEntity role = findRole(id);
        RoleResponse before = toResponse(role);
        role.setName(request.name());
        role.setDescription(request.description());
        role.setEnabled(request.enabled());
        RoleEntity saved = roleRepository.save(role);
        auditLogService.record("ROLE_UPDATE", "roles", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @PreAuthorize("hasAuthority('role:write')")
    @Transactional
    public void delete(Long id) {
        RoleEntity role = findRole(id);
        if (userRepository.existsByRoles_Id(id) || "SUPER_ADMIN".equalsIgnoreCase(role.getCode())) {
            throw new BusinessException(ErrorCode.ROLE_IN_USE);
        }
        auditLogService.record("ROLE_DELETE", "roles", String.valueOf(role.getId()), toResponse(role), null);
        roleRepository.delete(role);
    }

    @Override
    @PreAuthorize("hasAuthority('role:write')")
    @Transactional
    public RoleResponse updatePermissions(Long id, RolePermissionsUpdateRequest request) {
        RoleEntity role = findRole(id);
        RoleResponse before = toResponse(role);
        role.setPermissions(resolvePermissions(request.permissionCodes()));
        RoleEntity saved = roleRepository.save(role);
        auditLogService.record("ROLE_PERMISSIONS_UPDATE", "roles", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    private RoleEntity findRole(Long id) {
        return roleRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND));
    }

    private Set<PermissionEntity> resolvePermissions(List<String> permissionCodes) {
        if (permissionCodes == null || permissionCodes.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<String> distinctCodes = permissionCodes.stream()
                .filter(code -> code != null && !code.isBlank())
                .distinct()
                .toList();
        List<PermissionEntity> permissions = permissionRepository.findByCodeIn(distinctCodes);
        if (permissions.size() != distinctCodes.size()) {
            throw new BusinessException(ErrorCode.PERMISSION_NOT_FOUND);
        }
        return new LinkedHashSet<>(permissions);
    }

    private Specification<RoleEntity> keywordSpec(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return (root, query, cb) -> {
                query.distinct(true);
                return cb.conjunction();
            };
        }
        return (root, query, cb) -> {
            query.distinct(true);
            return cb.or(
                    cb.like(cb.lower(root.get("code")), "%" + keyword.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"));
        };
    }

    private RoleResponse toResponse(RoleEntity role) {
        return new RoleResponse(
                role.getId(),
                role.getCode(),
                role.getName(),
                role.getDescription(),
                role.isEnabled(),
                role.getPermissions().stream().map(PermissionEntity::getCode).distinct().toList());
    }
}

