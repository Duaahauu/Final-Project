package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.modules.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
    boolean existsByName(String name);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_roles
        SET role_id = :userRoleId
        WHERE role_id = :deletedRoleId
""", nativeQuery = true)
    void reassignUsersToUserRole(Long deletedRoleId, Long userRoleId);
}
