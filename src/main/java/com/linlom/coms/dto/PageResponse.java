package com.linlom.coms.dto;

import java.util.List;
import lombok.Getter;

@Getter
public class PageResponse<T> {
  private final List<T> records;
  private final long total;
  private final int page;
  private final int size;

  private PageResponse(List<T> records, long total, int page, int size) {
    this.records = records;
    this.total = total;
    this.page = page;
    this.size = size;
  }

  public static <T> PageResponse<T> of(List<T> data, long total, int page, int size) {
    return new PageResponse<>(data, total, page, size);
  }
}
