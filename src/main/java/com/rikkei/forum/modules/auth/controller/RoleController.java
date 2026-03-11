package com.rikkei.forum.modules.auth.controller;

import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.auth.service.service.RoleService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class RoleController {

    private final RoleService roleService;

    // GET /admin/roles — Lấy danh sách tất cả role
    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    // POST /admin/roles — Tạo role mới
    @PostMapping
    public ResponseEntity<Role> createRole(@RequestParam @NotBlank String name) {
        Role role = roleService.findOrCreate(name);
        return ResponseEntity.status(HttpStatus.CREATED).body(role);
    }

    // DELETE /admin/roles/{id} — Xóa role
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }

    // POST /admin/roles/{roleId}/users/{userId} — Gán role cho user
    @PostMapping("/{roleId}/users/{userId}")
    public ResponseEntity<Void> assignRole(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        roleService.assignRoleToUser(userId, roleId);
        return ResponseEntity.ok().build();
    }

    // DELETE /admin/roles/{roleId}/users/{userId} — Thu hồi role khỏi user
    @DeleteMapping("/{roleId}/users/{userId}")
    public ResponseEntity<Void> revokeRole(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        roleService.revokeRoleFromUser(userId, roleId);
        return ResponseEntity.noContent().build();
    }
}