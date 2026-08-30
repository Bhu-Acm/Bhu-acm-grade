package com.acmgrade.web.users;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.UserStatus;
import com.acmgrade.infra.persistence.entity.RoleEntity;
import com.acmgrade.infra.persistence.entity.UserEntity;
import com.acmgrade.infra.persistence.repository.RoleRepository;
import com.acmgrade.infra.persistence.repository.UserRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.users.dto.UserCreateRequest;
import com.acmgrade.web.users.dto.UserQueryRequest;
import com.acmgrade.web.users.dto.UserResetPasswordRequest;
import com.acmgrade.web.users.dto.UserResponse;
import com.acmgrade.web.users.dto.UserRolesUpdateRequest;
import com.acmgrade.web.users.dto.UserStatusUpdateRequest;
import com.acmgrade.web.users.dto.UserUpdateRequest;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementServiceImpl implements UserManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public UserManagementServiceImpl(UserRepository userRepository,
                                     RoleRepository roleRepository,
                                     PasswordEncoder passwordEncoder,
                                     AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    @Override
    @PreAuthorize("hasAuthority('user:read')")
    @Transactional(readOnly = true)
    public ApiPageResponse<UserResponse> list(UserQueryRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size());
        Specification<UserEntity> spec = Specification.where(keywordSpec(request.keyword()))
                .and(statusSpec(request.status()))
                .and(roleCodeSpec(request.roleCode()));
        var page = userRepository.findAll(spec, pageable);
        return new ApiPageResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    @PreAuthorize("hasAuthority('user:read')")
    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return toResponse(findUser(id));
    }

    @Override
    @PreAuthorize("hasAuthority('user:write')")
    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }
        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStudentId(request.studentId());
        user.setStatus(request.status());
        user.setRoles(resolveRoles(request.roleCodes()));
        UserEntity saved = userRepository.save(user);
        auditLogService.record("USER_CREATE", "users", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @PreAuthorize("hasAuthority('user:write')")
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        UserEntity user = findUser(id);
        if (!Objects.equals(user.getUsername(), request.username()) && userRepository.existsByUsername(request.username())) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }
        UserResponse before = toResponse(user);
        user.setUsername(request.username());
        user.setStudentId(request.studentId());
        UserEntity saved = userRepository.save(user);
        auditLogService.record("USER_UPDATE", "users", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @PreAuthorize("hasAuthority('user:write')")
    @Transactional
    public UserResponse changeStatus(Long id, UserStatusUpdateRequest request) {
        UserEntity user = findUser(id);
        UserResponse before = toResponse(user);
        user.setStatus(request.status());
        UserEntity saved = userRepository.save(user);
        auditLogService.record("USER_STATUS_CHANGE", "users", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @PreAuthorize("hasAuthority('user:write')")
    @Transactional
    public void resetPassword(Long id, UserResetPasswordRequest request) {
        UserEntity user = findUser(id);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        auditLogService.record("USER_PASSWORD_RESET", "users", String.valueOf(user.getId()), null, "password-reset");
    }

    @Override
    @PreAuthorize("hasAuthority('user:write')")
    @Transactional
    public UserResponse updateRoles(Long id, UserRolesUpdateRequest request) {
        UserEntity user = findUser(id);
        UserResponse before = toResponse(user);
        user.setRoles(resolveRoles(request.roleCodes()));
        UserEntity saved = userRepository.save(user);
        auditLogService.record("USER_ROLES_UPDATE", "users", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    private UserEntity findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private Set<RoleEntity> resolveRoles(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<String> distinctCodes = roleCodes.stream()
                .filter(code -> code != null && !code.isBlank())
                .distinct()
                .toList();
        List<RoleEntity> roles = roleRepository.findByCodeIn(distinctCodes);
        if (roles.size() != distinctCodes.size()) {
            throw new BusinessException(ErrorCode.ROLE_NOT_FOUND);
        }
        return new LinkedHashSet<>(roles);
    }

    private Specification<UserEntity> keywordSpec(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return (root, query, cb) -> {
                query.distinct(true);
                return cb.conjunction();
            };
        }
        return (root, query, cb) -> {
            query.distinct(true);
            return cb.like(cb.lower(root.get("username")), "%" + keyword.toLowerCase() + "%");
        };
    }

    private Specification<UserEntity> statusSpec(UserStatus status) {
        if (status == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private Specification<UserEntity> roleCodeSpec(String roleCode) {
        if (roleCode == null || roleCode.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> {
            query.distinct(true);
            var roleJoin = root.join("roles", JoinType.LEFT);
            return cb.equal(roleJoin.get("code"), roleCode);
        };
    }

    private UserResponse toResponse(UserEntity user) {
        List<String> roleCodes = user.getRoles().stream()
                .map(RoleEntity::getCode)
                .distinct()
                .toList();
        List<String> permissionCodes = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getCode())
                .distinct()
                .toList();
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getStudentId(),
                user.getStatus(),
                roleCodes,
                permissionCodes,
                user.getLastLoginAt());
    }
}

