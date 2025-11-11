package com.linlom.coms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentSettingRequest {

  @NotBlank(message = "部门名称不能为空")
  @Size(max = 64, message = "部门名称不能超过64个字符")
  private String name;
}
