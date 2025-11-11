package com.linlom.coms.repository;

import com.linlom.coms.domain.Role;
import com.linlom.coms.domain.RoleType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByName(RoleType name);
}
