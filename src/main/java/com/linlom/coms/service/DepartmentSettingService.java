package com.linlom.coms.service;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.dto.DepartmentSettingRequest;
import com.linlom.coms.dto.DepartmentSettingResponse;
import com.linlom.coms.repository.DepartmentRepository;
import com.linlom.coms.repository.UserRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentSettingService {

  private final DepartmentRepository departmentRepository;
  private final UserRepository userRepository;
  private final AuditService auditService;

  @Transactional(readOnly = true)
  public DepartmentSettingResponse currentSetting() {
    Department department =
        departmentRepository.findAll().stream()
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("尚未配置部门"));
    return new DepartmentSettingResponse(department.getId(), department.getName());
  }

  @Transactional
  public DepartmentSettingResponse updateSetting(DepartmentSettingRequest request) {
    enforceManager();
    Department department =
        departmentRepository.findAll().stream()
            .findFirst()
            .orElseGet(() -> departmentRepository.save(new Department(request.getName().trim())));
    department.setName(request.getName().trim());
    Department saved = departmentRepository.save(department);
    auditService.log("UPDATE_DEPARTMENT", saved.getId().toString(), "更新部门名称");
    return new DepartmentSettingResponse(saved.getId(), saved.getName());
  }

  private void enforceManager() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) {
      throw new IllegalStateException("未登录");
    }
    User user =
        userRepository
            .findByAccount(authentication.getName().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new IllegalStateException("账号不存在"));
    if (user.getRole().getName() != RoleType.MANAGER) {
      throw new IllegalStateException("只有系统管理员可以修改部门设置");
    }
  }
}
