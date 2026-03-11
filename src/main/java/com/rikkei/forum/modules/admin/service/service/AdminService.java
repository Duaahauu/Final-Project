package com.rikkei.forum.modules.admin.service.service;

import com.rikkei.forum.modules.admin.entity.TestItem;

import java.util.List;

public interface AdminService {

    List<TestItem> getAll();

    TestItem create(String name);
}