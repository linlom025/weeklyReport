package com.linlom.coms.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReportResponse {
  private Long id;
  private String content;
  private String lastContent;
  private int weekCount;
  private int year;
  private boolean submitted;
  private Instant createdAt;
  private Instant updatedAt;
  private String authorName;
}
