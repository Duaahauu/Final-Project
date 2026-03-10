package com.rikkei.forum.modules.auth.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.repository.RoleRepository;
import com.rikkei.forum.modules.auth.service.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Role findOrCreate(String name) {
        log.info("Đang tìm kiếm Vai trò: {}", name);
        return roleRepository.findByName(name)
                .orElseGet(() -> {
                    log.warn("Không tìm thấy Vai trò: {}, đang khởi tạo...", name);
                    return roleRepository.save(Role.builder().name(name).build());
                });
    }

    @Override
    public Role findById(Long id) {
        log.info("Đang tìm kiếm Vai trò theo ID: {}", id);
        return roleRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Không tìm thấy Vai trò theo ID: {}", id);
                    return new ApiException(ErrorCode.ROLE_NOT_FOUND);
                });
    }

    @Override
    public void deleteRole(Long id) {

    }


}
