package com.linlom.coms.dto;

import java.time.Instant;
import java.util.List;
import lombok.Getter;

@Getter
public class DepartmentStatsResponse {
  private final int weekCount;
  private final int year;
  private final List<Item> submitted;
  private final List<PendingItem> pending;

  public DepartmentStatsResponse(
      int weekCount, int year, List<Item> submitted, List<PendingItem> pending) {
    this.weekCount = weekCount;
    this.year = year;
    this.submitted = submitted;
    this.pending = pending;
  }

  @Getter
  public static class Item {
    private final Long userId;
    private final String username;
    private final int weekCount;
    private final int year;
    private final Instant submittedAt;
    private final String summary;

    public Item(
        Long userId,
        String username,
        int weekCount,
        int year,
        Instant submittedAt,
        String summary) {
      this.userId = userId;
      this.username = username;
      this.weekCount = weekCount;
      this.year = year;
      this.submittedAt = submittedAt;
      this.summary = summary;
    }
  }

  @Getter
  public static class PendingItem {
    private final Long userId;
    private final String username;
    private final int weekCount;
    private final int year;

    public PendingItem(Long userId, String username, int weekCount, int year) {
      this.userId = userId;
      this.username = username;
      this.weekCount = weekCount;
      this.year = year;
    }
  }
}
