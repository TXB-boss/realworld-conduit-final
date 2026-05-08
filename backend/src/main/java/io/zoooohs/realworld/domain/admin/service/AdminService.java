package io.zoooohs.realworld.domain.admin.service;

import io.zoooohs.realworld.domain.admin.dto.AdminDto;

public interface AdminService {
    AdminDto.BatchCreateResponse batchCreate(AdminDto.BatchCreateRequest request);
    AdminDto.UserListResponse getAllUsers();
    void deleteUser(Long userId);
    AdminDto.UserInfo loginAsUser(Long userId);
}
