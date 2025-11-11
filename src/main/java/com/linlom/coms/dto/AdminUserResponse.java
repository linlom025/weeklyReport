package com.linlom.coms.dto;

import com.linlom.coms.domain.RoleType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminUserResponse {
  private Long id;
  private String account;
  private String username;
  private RoleType role;
  private boolean ignored;
}
