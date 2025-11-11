package com.linlom.coms.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.Role;
import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.dto.AdminUserRequest;
import com.linlom.coms.dto.AdminUserResponse;
import com.linlom.coms.repository.DepartmentRepository;
import com.linlom.coms.repository.RoleRepository;
import com.linlom.coms.repository.UserRepository;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class AdminUserServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private RoleRepository roleRepository;
  @Mock private DepartmentRepository departmentRepository;
  @Mock private AuditService auditService;

  @InjectMocks private AdminUserService adminUserService;

  private AutoCloseable closeable;
  private User manager;
  private Department department;
  private Role managerRole;
  private Role employeeRole;

  @BeforeEach
  void setUp() {
    closeable = MockitoAnnotations.openMocks(this);
    managerRole = new Role(RoleType.MANAGER, "系统管理员");
    employeeRole = new Role(RoleType.EMPLOYEE, "普通成员");
    department = new Department("唯一部门");
    manager = new User();
    manager.setAccount("admin");
    manager.setUsername("管理员");
    manager.setRole(managerRole);
    manager.setDepartment(department);

    when(roleRepository.findByName(RoleType.MANAGER)).thenReturn(Optional.of(managerRole));
    when(roleRepository.findByName(RoleType.EMPLOYEE)).thenReturn(Optional.of(employeeRole));
    when(departmentRepository.findAll()).thenReturn(java.util.List.of(department));
    when(userRepository.findByAccount("admin")).thenReturn(Optional.of(manager));

    SecurityContextHolder.getContext()
        .setAuthentication(
            new UsernamePasswordAuthenticationToken(
                manager.getAccount(),
                null,
                Collections.singleton(() -> "ROLE_" + managerRole.getName())));
  }

  @AfterEach
  void tearDown() throws Exception {
    closeable.close();
    SecurityContextHolder.clearContext();
  }

  @Test
  void createUser_shouldReturnResponse() {
    AdminUserRequest request = new AdminUserRequest();
    request.setAccount("userX");
    request.setUsername("成员X");
    request.setPassword("pwd");
    request.setRole("EMPLOYEE");
    request.setIgnored(false);

    User saved = new User();
    saved.setId(10L);
    saved.setAccount("userx");
    saved.setUsername("成员X");
    saved.setRole(employeeRole);
    saved.setDepartment(department);

    when(userRepository.findByAccount("userx")).thenReturn(Optional.empty());
    when(userRepository.save(any())).thenReturn(saved);

    AdminUserResponse response = adminUserService.createUser(request);

    assertThat(response.getAccount()).isEqualTo("userx");
    verify(auditService).log(eq("CREATE_USER"), eq("userx"), anyString());
  }

  @Test
  void createUser_shouldFailWhenDuplicate() {
    when(userRepository.findByAccount("userx")).thenReturn(Optional.of(new User()));
    AdminUserRequest request = new AdminUserRequest();
    request.setAccount("userx");
    request.setUsername("成员");
    request.setPassword("pwd");
    request.setRole("EMPLOYEE");

    assertThatThrownBy(() -> adminUserService.createUser(request))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("账号已存在");
  }
}
