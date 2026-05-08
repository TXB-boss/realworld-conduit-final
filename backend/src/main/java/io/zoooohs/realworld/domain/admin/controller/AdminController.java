package io.zoooohs.realworld.domain.admin.controller;

import io.zoooohs.realworld.domain.admin.dto.AdminDto;
import io.zoooohs.realworld.domain.admin.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @PostMapping("/batch-create")
    public ResponseEntity<AdminDto.BatchCreateResponse> batchCreate(@RequestBody AdminDto.BatchCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.batchCreate(request));
    }

    @GetMapping("/users")
    public ResponseEntity<AdminDto.UserListResponse> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{userId}/login")
    public ResponseEntity<AdminDto.UserInfo> loginAsUser(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.loginAsUser(userId));
    }
}
