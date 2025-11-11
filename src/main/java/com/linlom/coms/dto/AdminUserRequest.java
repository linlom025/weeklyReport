package com.linlom.coms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserRequest {

  @NotBlank(message = "账号不能为空")
  @Size(max = 64, message = "账号长度不能超过64")
  private String account;

  @NotBlank(message = "用户名不能为空")
  @Size(max = 64, message = "用户名长度不能超过64")
  private String username;

  @NotBlank(message = "密码不能为空")
  @Size(max = 128, message = "密码长度不能超过128")
  private String password;

  @NotNull(message = "角色不能为空")
  private String role;

  private boolean ignored;
}
