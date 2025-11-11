package com.linlom.coms.dto;

import javax.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

  @NotBlank(message = "账号不能为空")
  private String account;

  @NotBlank(message = "密码不能为空")
  private String password;

  private boolean rememberMe = true;
}
