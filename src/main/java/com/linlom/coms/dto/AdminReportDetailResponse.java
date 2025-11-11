package com.linlom.coms.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminReportDetailResponse {
  private Long id;
  private Long authorId;
  private String authorName;
  private int weekCount;
  private int year;
  private Instant submittedAt;
  private String content;
  private String lastContent;
}
