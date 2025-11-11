package com.linlom.coms.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuditLogResponse {
  private Long id;
  private String actorAccount;
  private String actorRole;
  private String action;
  private String target;
  private String detail;
  private Instant createdAt;
}
