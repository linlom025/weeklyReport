package com.linlom.coms.controller;

import com.linlom.coms.dto.AdminUserRequest;
import com.linlom.coms.dto.AdminUserResponse;
import com.linlom.coms.dto.ApiResponse;
import com.linlom.coms.dto.PageResponse;
import com.linlom.coms.service.AdminUserService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class AdminUserController {

  private final AdminUserService adminUserService;

  @GetMapping
  public ApiResponse<PageResponse<AdminUserResponse>> list(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String keyword) {
    return ApiResponse.success(adminUserService.listUsers(page, size, keyword));
  }

  @PostMapping
  public ApiResponse<AdminUserResponse> create(@Valid @RequestBody AdminUserRequest request) {
    return ApiResponse.success(adminUserService.createUser(request));
  }

  @PutMapping("/{userId}")
  public ApiResponse<AdminUserResponse> update(
      @PathVariable Long userId, @Valid @RequestBody AdminUserRequest request) {
    return ApiResponse.success(adminUserService.updateUser(userId, request));
  }

  @DeleteMapping("/{userId}")
  public ApiResponse<Void> delete(@PathVariable Long userId) {
    adminUserService.deleteUser(userId);
    return ApiResponse.successMessage("deleted");
  }
}
