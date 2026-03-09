package com.rikkei.forum.modules.auth.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.repository.RoleRepository;
import com.rikkei.forum.modules.auth.service.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Role findOrCreate(String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    @Override
    public Role findById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.ROLE_NOT_FOUND));
    }

    @Override
    public void deleteRole(Long id) {

    }


}
