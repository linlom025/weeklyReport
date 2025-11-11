package com.linlom.coms.service;

import com.linlom.coms.domain.User;
import com.linlom.coms.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

  public UserResponse toResponse(User user) {
    return UserResponse.builder()
        .id(user.getId())
        .account(user.getAccount())
        .username(user.getUsername())
        .role(user.getRole().getName())
        .departmentName(user.getDepartment().getName())
        .ignored(user.isIgnored())
        .build();
  }
}
