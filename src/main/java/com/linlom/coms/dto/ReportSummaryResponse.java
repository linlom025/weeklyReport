package com.linlom.coms.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReportSummaryResponse {
  private Long id;
  private int weekCount;
  private int year;
  private Instant submittedAt;
  private String contentPreview;
}
