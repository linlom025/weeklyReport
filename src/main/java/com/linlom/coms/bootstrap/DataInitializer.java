package com.linlom.coms.bootstrap;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.Role;
import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.repository.DepartmentRepository;
import com.linlom.coms.repository.RoleRepository;
import com.linlom.coms.repository.UserRepository;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

  private final RoleRepository roleRepository;
  private final DepartmentRepository departmentRepository;
  private final UserRepository userRepository;

  @Override
  public void run(String... args) {
    initRoles();
    Department department =
        departmentRepository
            .findByName("唯一部门")
            .orElseGet(() -> departmentRepository.save(new Department("唯一部门")));
    initAdmin(department);
  }

  private void initRoles() {
    Map<RoleType, String> roleDesc = new HashMap<>();
    roleDesc.put(RoleType.MANAGER, "系统管理员");

    roleDesc.put(RoleType.EMPLOYEE, "普通成员");
    roleDesc.put(RoleType.QUIT, "已停用");
    Arrays.stream(RoleType.values())
        .forEach(
            type ->
                roleRepository
                    .findByName(type)
                    .orElseGet(
                        () ->
                            roleRepository.save(new Role(type, roleDesc.getOrDefault(type, "")))));
  }

  private void initAdmin(Department department) {
    userRepository
        .findByAccount("admin")
        .orElseGet(
            () -> {
              Role managerRole =
                  roleRepository
                      .findByName(RoleType.MANAGER)
                      .orElseThrow(() -> new IllegalStateException("角色缺失"));
              User admin = new User();
              admin.setAccount("admin");
              admin.setUsername("系统管理员");
              admin.setDepartment(department);
              admin.setRole(managerRole);
              admin.setPassword("Admin123!");
              admin.setIgnored(false);
              admin.setEnabled(true);
              log.info("初始化管理员账号: admin / Admin123!");
              return userRepository.save(admin);
            });
  }
}
