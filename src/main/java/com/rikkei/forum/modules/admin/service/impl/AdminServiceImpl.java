package com.rikkei.forum.modules.admin.service.impl;

import com.rikkei.forum.modules.admin.entity.TestItem;
import com.rikkei.forum.modules.admin.repository.AdminRepository;
import com.rikkei.forum.modules.admin.service.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;

    @Override
    public List<TestItem> getAll() {
        return adminRepository.findAll();
    }

    @Override
    public TestItem create(String name) {
        return adminRepository.save(TestItem.builder().name(name).build());
    }
}