package com.acmgrade.infra.persistence.service;

import com.acmgrade.domain.shared.enums.UserStatus;
import com.acmgrade.domain.shared.enums.PermissionCode;
import com.acmgrade.infra.config.AcmGradeAuthProperties;
import com.acmgrade.infra.persistence.entity.PermissionEntity;
import com.acmgrade.infra.persistence.entity.RoleEntity;
import com.acmgrade.infra.persistence.entity.UserEntity;
import com.acmgrade.infra.persistence.repository.PermissionRepository;
import com.acmgrade.infra.persistence.repository.RoleRepository;
import com.acmgrade.infra.persistence.repository.UserRepository;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UserAccountInitializer implements ApplicationRunner {

    private final AcmGradeAuthProperties authProperties;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountInitializer(AcmGradeAuthProperties authProperties,
                                  RoleRepository roleRepository,
                                  PermissionRepository permissionRepository,
                                  UserRepository userRepository,
                                  PasswordEncoder passwordEncoder) {
        this.authProperties = authProperties;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedPermissions();
        if (authProperties.getDemoAccounts() == null || authProperties.getDemoAccounts().isEmpty()) {
            return;
        }
        for (AcmGradeAuthProperties.DemoAccount account : authProperties.getDemoAccounts()) {
            Set<RoleEntity> roles = account.getRoles().stream()
                    .map(this::ensureRole)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            if (userRepository.existsByUsername(account.getUsername())) {
                continue;
            }
            UserEntity user = new UserEntity();
            user.setUsername(account.getUsername());
            user.setPasswordHash(passwordEncoder.encode(account.getPassword()));
            user.setStatus(account.isEnabled() ? UserStatus.ACTIVE : UserStatus.DISABLED);
            user.setRoles(roles);
            userRepository.save(user);
        }
    }

    private void seedPermissions() {
        for (PermissionCode permissionCode : PermissionCode.values()) {
            ensurePermission(permissionCode);
        }
        ensureRolePermission("SUPER_ADMIN", Set.of(
                PermissionCode.AUTH_ME.code(),
                PermissionCode.USER_READ.code(),
                PermissionCode.USER_WRITE.code(),
                PermissionCode.ROLE_READ.code(),
                PermissionCode.ROLE_WRITE.code(),
                PermissionCode.PERMISSION_READ.code(),
                PermissionCode.PERMISSION_WRITE.code(),
                PermissionCode.AUDIT_READ.code(),
                PermissionCode.DASHBOARD_VIEW.code(),
                PermissionCode.STUDENT_READ.code(),
                PermissionCode.STUDENT_WRITE.code(),
                PermissionCode.PERIOD_READ.code(),
                PermissionCode.PERIOD_WRITE.code(),
                PermissionCode.ATTENDANCE_READ.code(),
                PermissionCode.ATTENDANCE_WRITE.code(),
                PermissionCode.NOWCODER_READ.code(),
                PermissionCode.NOWCODER_WRITE.code(),
                PermissionCode.CODEFORCES_READ.code(),
                PermissionCode.CODEFORCES_WRITE.code(),
                PermissionCode.SYNC_WRITE.code(),
                PermissionCode.SCORE_READ.code(),
                PermissionCode.SCORE_WRITE.code(),
                PermissionCode.RULE_READ.code(),
                PermissionCode.RULE_WRITE.code(),
                PermissionCode.IMPORT_WRITE.code(),
                PermissionCode.REPORT_READ.code()));
        ensureRolePermission("COACH", Set.of(
                PermissionCode.AUTH_ME.code(),
                PermissionCode.DASHBOARD_VIEW.code(),
                PermissionCode.STUDENT_READ.code(),
                PermissionCode.STUDENT_WRITE.code(),
                PermissionCode.PERIOD_READ.code(),
                PermissionCode.PERIOD_WRITE.code(),
                PermissionCode.ATTENDANCE_READ.code(),
                PermissionCode.ATTENDANCE_WRITE.code(),
                PermissionCode.NOWCODER_READ.code(),
                PermissionCode.NOWCODER_WRITE.code(),
                PermissionCode.CODEFORCES_READ.code(),
                PermissionCode.CODEFORCES_WRITE.code(),
                PermissionCode.SYNC_WRITE.code(),
                PermissionCode.SCORE_READ.code(),
                PermissionCode.SCORE_WRITE.code(),
                PermissionCode.REPORT_READ.code(),
                PermissionCode.IMPORT_WRITE.code()));
        ensureRolePermission("STUDENT", Set.of(
                PermissionCode.AUTH_ME.code(),
                PermissionCode.SCORE_READ.code(),
                PermissionCode.REPORT_READ.code()));
    }

    private RoleEntity ensureRole(String code) {
        return roleRepository.findByCode(code)
                .orElseGet(() -> {
                    RoleEntity role = new RoleEntity();
                    role.setCode(code);
                    role.setName(code);
                    role.setEnabled(true);
                    return roleRepository.save(role);
                });
    }

    private void ensureRolePermission(String roleCode, Set<String> permissionCodes) {
        RoleEntity role = ensureRole(roleCode);
        Set<PermissionEntity> permissions = permissionCodes.stream()
                .map(this::ensurePermissionByCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        role.setPermissions(permissions);
        roleRepository.save(role);
    }

    private PermissionEntity ensurePermission(PermissionCode permissionCode) {
        return ensurePermissionByCode(permissionCode.code(), permissionCode.description());
    }

    private PermissionEntity ensurePermissionByCode(String code) {
        return ensurePermissionByCode(code, code);
    }

    private PermissionEntity ensurePermissionByCode(String code, String description) {
        return permissionRepository.findByCode(code)
                .orElseGet(() -> {
                    PermissionEntity permission = new PermissionEntity();
                    permission.setCode(code);
                    permission.setName(description);
                    permission.setDescription(description);
                    permission.setModuleName(code.contains(":") ? code.substring(0, code.indexOf(':')) : "system");
                    permission.setEnabled(true);
                    return permissionRepository.save(permission);
                });
    }
}
