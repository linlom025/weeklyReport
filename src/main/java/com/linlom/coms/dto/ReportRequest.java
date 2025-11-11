package com.linlom.coms.dto;

import javax.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportRequest {

  @NotBlank(message = "周报内容不能为空")
  private String content;

  private String lastContent;

  private boolean overwrite = false;
}
