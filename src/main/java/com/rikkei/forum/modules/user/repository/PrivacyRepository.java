package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.modules.user.entity.UserPrivacySettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrivacyRepository extends JpaRepository<UserPrivacySettings, Long> {
}
