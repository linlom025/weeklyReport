package com.linlom.coms.service;

import com.linlom.coms.domain.User;
import com.linlom.coms.dto.UserResponse;
import com.linlom.coms.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;

  @Transactional(readOnly = true)
  public UserResponse currentUserProfile() {
    String account =
        Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .map(Authentication::getName)
            .orElseThrow(() -> new IllegalStateException("未登录"));
    User user =
        userRepository
            .findByAccount(account)
            .orElseThrow(() -> new IllegalStateException("账号不存在"));
    return userMapper.toResponse(user);
  }
}
