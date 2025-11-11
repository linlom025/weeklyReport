package com.linlom.coms.repository;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByAccount(String account);

  List<User> findAllByDepartment(Department department);

  Page<User> findByAccountContainingIgnoreCaseOrUsernameContainingIgnoreCase(
      String account, String username, Pageable pageable);
}
