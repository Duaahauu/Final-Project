package com.rikkei.forum.modules.user.controller;

import com.rikkei.forum.modules.user.dto.request.RoleRequest;
import com.rikkei.forum.modules.user.dto.request.RoleUpdateRequest;
import com.rikkei.forum.modules.user.dto.response.RoleResponse;
import com.rikkei.forum.modules.user.service.service.RoleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {

    private final RoleService roleService;

    // GET /admin/roles — Lấy danh sách tất cả role
    @GetMapping
    public ResponseEntity<List<RoleResponse>> getAllRoles() {
        log.info("Hiển thị danh sách các Vai trò");
        List<RoleResponse> roles = roleService.getAllRoles();
        ResponseEntity<List<RoleResponse>> response = ResponseEntity.ok(roles);
        log.info("Hiển thị Vai trò thành công. Số lượng Vai trò hiện có: {}", roles.size());
        return response;
    }

    // POST /admin/roles — Tạo role mới
    @PostMapping
    public ResponseEntity<RoleResponse> createRole(@RequestBody @Valid RoleRequest request) {
        RoleResponse role = roleService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(role);
    }

    // PUT /admin/roles/{id} — Cập nhật role
    @PutMapping("/{name}")
    public ResponseEntity<RoleResponse> updateRole(@PathVariable String name, @RequestBody RoleUpdateRequest request) {
        return ResponseEntity.ok(roleService.update(name, request));
    }

    // DELETE /admin/roles/{id} — Xóa role
    @DeleteMapping("/{name}")
    public ResponseEntity<String> deleteRole(@PathVariable String name) {
        roleService.deleteRole(name);
        return ResponseEntity.ok("Đã xóa role: " + name);
    }

    // POST /admin/roles/{roleId}/users/{userId} — Gán role cho user
    @PostMapping("/{role}/users/{userId}")
    public ResponseEntity<String> assignRole(
            @PathVariable String role,
            @PathVariable Long userId) {
        roleService.assignRoleToUser(userId, role);
        return ResponseEntity.ok("Đã gán role " + role + " cho user: " + userId);
    }

    // DELETE /admin/roles/{roleId}/users/{userId} — Thu hồi role khỏi user
    @DeleteMapping("/{role}/users/{userId}")
    public ResponseEntity<String> revokeRole(
            @PathVariable String role,
            @PathVariable Long userId) {
        roleService.revokeRoleFromUser(userId, role);
        return ResponseEntity.ok("Đã thu hồi role " + role + " cho user: " + userId);
    }
}