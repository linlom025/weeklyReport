package com.linlom.coms.service;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.Role;
import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.dto.AdminUserRequest;
import com.linlom.coms.dto.AdminUserResponse;
import com.linlom.coms.dto.PageResponse;
import com.linlom.coms.service.AuditService;
import com.linlom.coms.repository.DepartmentRepository;
import com.linlom.coms.repository.RoleRepository;
import com.linlom.coms.repository.UserRepository;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserService {

  private final UserRepository userRepository;
  private final AuditService auditService;
  private final RoleRepository roleRepository;
  private final DepartmentRepository departmentRepository;

  @Transactional(readOnly = true)
  public PageResponse<AdminUserResponse> listUsers(int page, int size, String keyword) {
    Page<User> users;
    if (keyword == null || keyword.trim().isEmpty()) {
      users = userRepository.findAll(PageRequest.of(page, size));
    } else {
      String normalized = keyword.trim();
      users =
          userRepository.findByAccountContainingIgnoreCaseOrUsernameContainingIgnoreCase(
              normalized, normalized, PageRequest.of(page, size));
    }
    return PageResponse.of(
        users.getContent().stream().map(this::toResponse).collect(Collectors.toList()),
        users.getTotalElements(),
        users.getNumber(),
        users.getSize());
  }

  @Transactional
  public AdminUserResponse createUser(AdminUserRequest request) {
    enforceManager();
    String account = request.getAccount().trim().toLowerCase(Locale.ROOT);
    if (userRepository.findByAccount(account).isPresent()) {
      throw new IllegalStateException("账号已存在");
    }
    Role role = resolveRole(request.getRole());
    Department department = defaultDepartment();
    User user = new User();
    user.setAccount(account);
    user.setUsername(request.getUsername().trim());
    user.setPassword(request.getPassword());
    user.setRole(role);
    user.setDepartment(department);
    user.setIgnored(request.isIgnored());
    user.setEnabled(true);
    User saved = userRepository.save(user);
    auditService.log("CREATE_USER", saved.getAccount(), "新增用户");
    return toResponse(saved);
  }

  @Transactional
  public AdminUserResponse updateUser(Long userId, AdminUserRequest request) {
    enforceManager();
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new IllegalStateException("用户不存在"));
    if ("admin".equals(user.getAccount()) && request.isIgnored()) {
      throw new IllegalStateException("管理员账号不可忽略");
    }
    user.setUsername(request.getUsername().trim());
    user.setPassword(request.getPassword());
    user.setIgnored(request.isIgnored());
    user.setRole(resolveRole(request.getRole()));
    User saved = userRepository.save(user);
    auditService.log("UPDATE_USER", saved.getAccount(), "修改用户信息");
    return toResponse(saved);
  }

  @Transactional
  public void deleteUser(Long userId) {
    enforceManager();
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new IllegalStateException("用户不存在"));
    if ("admin".equals(user.getAccount())) {
      throw new IllegalStateException("管理员账号不可删除");
    }
    userRepository.delete(user);
    auditService.log("DELETE_USER", user.getAccount(), "删除用户");
  }

  private Role resolveRole(String roleName) {
    RoleType roleType = RoleType.valueOf(roleName.toUpperCase(Locale.ROOT));
    return roleRepository
        .findByName(roleType)
        .orElseThrow(() -> new IllegalStateException("角色不存在"));
  }

  private Department defaultDepartment() {
    return departmentRepository
        .findAll()
        .stream()
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("请先配置部门"));
  }

  private void enforceManager() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) {
      throw new IllegalStateException("未登录");
    }
    Optional<User> userOptional =
        userRepository.findByAccount(authentication.getName().toLowerCase(Locale.ROOT));
    User user = userOptional.orElseThrow(() -> new IllegalStateException("账号不存在"));
    if (user.getRole().getName() != RoleType.MANAGER) {
      throw new IllegalStateException("只有系统管理员可以操作");
    }
  }

  private AdminUserResponse toResponse(User user) {
    return AdminUserResponse.builder()
        .id(user.getId())
        .account(user.getAccount())
        .username(user.getUsername())
        .role(user.getRole().getName())
        .ignored(user.isIgnored())
        .build();
  }
}
