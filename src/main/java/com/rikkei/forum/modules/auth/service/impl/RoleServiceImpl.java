package com.rikkei.forum.modules.auth.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.RoleRepository;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.modules.auth.service.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String adminEmail;
    @Value("${admin.password}")
    private String adminPassword;
    @Value("${admin.username}")
    private String adminUsername;
    @Value("${admin.fullname}")
    private String adminFullname;

    private static final List<String> DEFAULT_ROLES = List.of(
            "ROLE_USER", "ROLE_MODERATOR", "ROLE_ADMIN"
    );

    @PostConstruct
    @Transactional
    public void init() {
        createAdmin();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional
    public Role findOrCreate(String name) {
        log.info("Đang tìm kiếm Vai trò: {}", name);
        return roleRepository.findByName("ROLE_" + name)
                .orElseGet(() -> {
                    log.warn("Không tìm thấy Vai trò: {}, đang khởi tạo...", name);
                    return roleRepository.save(Role.builder().name("ROLE_" + name).build());
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Role findById(Long id) {
        log.info("Đang tìm kiếm Vai trò theo ID: {}", id);
        return roleRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Không tìm thấy Vai trò theo ID: {}", id);
                    return new ApiException(ErrorCode.ROLE_NOT_FOUND);
                });
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        Role role = findById(id);
        log.info("Đang xóa Vai trò: {}", role.getName());
        roleRepository.delete(role);
    }

    @Override
    @Transactional
    public void assignRoleToUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        Role role = findById(roleId);

        if (user.getRoles().contains(role)) {
            throw new ApiException(ErrorCode.ROLE_ALREADY_ASSIGNED);
        }

        user.getRoles().add(role);
        userRepository.save(user);
        log.info("Gán vai trò {} cho userId={}", role.getName(), userId);
    }


    @Override
    @Transactional
    public void createAdmin() {
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Tài khoản admin đã tồn tại, bỏ qua.");
            return;
        }
        Role adminRole = findOrCreate("ROLE_ADMIN");
        User admin = User.builder()
                .email(adminEmail)
                .username(adminUsername)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .fullName(adminFullname)
                .roles(Set.of(adminRole))
                .build();
        userRepository.save(admin);
        log.info("Đã tạo tài khoản admin: {}", adminEmail);
    }

    @Override
    @Transactional
    public void revokeRoleFromUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        Role role = findById(roleId);

        if (!user.getRoles().contains(role)) {
            throw new ApiException(ErrorCode.ROLE_NOT_ASSIGNED);
        }

        user.getRoles().remove(role);
        userRepository.save(user);
        log.info("Thu hồi vai trò {} khỏi userId={}", role.getName(), userId);
    }
}