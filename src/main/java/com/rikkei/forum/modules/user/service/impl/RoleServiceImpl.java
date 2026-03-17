package com.rikkei.forum.modules.user.service.impl;

import com.rikkei.forum.common.enums.SystemRole;
import com.rikkei.forum.common.mapper.RoleMapper;
import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.dto.request.RoleRequest;
import com.rikkei.forum.modules.user.dto.request.RoleUpdateRequest;
import com.rikkei.forum.modules.user.dto.response.RoleResponse;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.RoleRepository;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.modules.user.service.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {
        return roleRepository
                .findAll()
                .stream()
                .map(roleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse find(String name) {
        log.info("Đang tìm kiếm Vai trò: {}", name);
        return roleMapper.toResponse(
                roleRepository.findByName(name)
                        .orElseThrow(() -> {
                            log.warn("Không tìm thấy Vai trò: {}", name);
                            return new ApiException(ErrorCode.ROLE_NOT_FOUND);
                        })
        );
    }

    @Override
    public RoleResponse create(RoleRequest request) {
        log.info("Đang khởi tạo Vai trò: {}", request.name());
        if (roleRepository.existsByName("ROLE_" + request.name())) {
            log.warn("Vai trò đã tồn tại: {}", request.name());
            throw new ApiException(ErrorCode.ROLE_ALREADY_ASSIGNED);
        }

        log.info("Vai trò đã được khởi tạo: {}", request.name());
        Role role = Role
                .builder()
                .name("ROLE_" + request.name())
                .description(request.description())
                .build();

        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public RoleResponse update(String name, RoleUpdateRequest request) {
        Role role = roleRepository.findByName(name)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy Vai trò: {}", name);
                    return new ApiException(ErrorCode.ROLE_NOT_FOUND);
                });

        role.setDescription(request.description());
        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public void deleteRole(String name) {
        if (isSystemRole(name)) {
            throw new ApiException(ErrorCode.ROLE_DELETED_NOT_ALLOWED);
        }
        Role role = findRole(name);
        Role userRole = findRole("ROLE_USER");
        roleRepository.reassignUsersToUserRole(role.getId(), userRole.getId());
        log.info("Đang xóa Vai trò: {}", role.getName());
        roleRepository.delete(role);
        log.info("Đã xóa Vai trò : {}", role.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public void assignRoleToUser(Long userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        Role role = findRole(name);

        if (user.getRoles().contains(role)) {
            throw new ApiException(ErrorCode.ROLE_ALREADY_ASSIGNED);
        }

        user.getRoles().add(role);
        userRepository.save(user);
        log.info("Gán Vai trò {} cho userId={}", role.getName(), userId);
    }

    @Override
    @Transactional
    public void revokeRoleFromUser(Long userId, String name) {
        // Không cho phép thu hồi role USER và role ADMIN (role mặc định)
        if (Objects.equals(name, "ROLE_USER") || Objects.equals(name, "ROLE_ADMIN")) {
            throw new ApiException(ErrorCode.ROLE_REVOKED_NOT_ALLOWED);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        Role role = findRole(name);

        if (!user.getRoles().contains(role)) {
            throw new ApiException(ErrorCode.ROLE_NOT_ASSIGNED);
        }

        user.getRoles().remove(role);
        userRepository.save(user);
        log.info("Thu hồi vai trò {} khỏi userId={}", role.getName(), userId);
    }

    // helpers

    /**
     * Hàm bổ trợ để trả về Role thay cho RoleResponse. <br/>
     * Nếu sử dụng để trả response cho client, sử dụng {@link #find(String)}.
     *
     */
    @Override
    @Transactional(readOnly = true)
    public Role findRole(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ApiException(ErrorCode.ROLE_NOT_FOUND));
    }

    private boolean isSystemRole(String roleName) {
        return EnumSet.allOf(SystemRole.class)
                .stream()
                .anyMatch(r -> r.name().equals(roleName));
    }
}