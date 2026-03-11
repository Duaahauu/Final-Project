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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Role find(String name) {
        log.info("Đang tìm kiếm Vai trò: {}", name);
        return roleRepository.findByName("ROLE_" + name)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy Vai trò: {}", name);
                    return new ApiException(ErrorCode.ROLE_NOT_FOUND);
                });
    }

    @Override
    public Role create(String name) {
        if (roleRepository.existsByName(name)) {
            throw new ApiException(ErrorCode.ROLE_ALREADY_ASSIGNED);
        }

        return roleRepository.save(Role.builder().name(name).build());
    }

    @Override
    @Transactional
    public Role findOrCreate(String name) {
        String normalized = (name != null && name.startsWith("ROLE_")) ? name : "ROLE_" + name;
        return roleRepository.findByName(normalized).orElseGet(() -> {
            if (roleRepository.existsByName(normalized)) {
                return roleRepository.findByName(normalized).orElseThrow(() -> new ApiException(ErrorCode.ROLE_NOT_FOUND));
            }
            return roleRepository.save(Role.builder().name(normalized).build());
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

    // helper

    private Role findById(Long id) {
        log.info("Đang tìm kiếm Vai trò theo ID: {}", id);
        return roleRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Không tìm thấy Vai trò theo ID: {}", id);
                    return new ApiException(ErrorCode.ROLE_NOT_FOUND);
                });
    }
}
