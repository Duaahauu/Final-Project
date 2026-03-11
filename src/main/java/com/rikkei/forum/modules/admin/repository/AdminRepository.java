package com.rikkei.forum.modules.admin.repository;

import com.rikkei.forum.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<User, Long> {
}
