package com.linlom.coms.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {
  private final String token;
  private final long expiresIn;
  private final UserResponse user;
}
