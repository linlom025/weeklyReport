package com.linlom.coms.controller;

import com.linlom.coms.dto.AdminReportDetailResponse;
import com.linlom.coms.dto.AdminReportResponse;
import com.linlom.coms.dto.ApiResponse;
import com.linlom.coms.dto.PageResponse;
import com.linlom.coms.service.ReportService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('MANAGER')")
@RequiredArgsConstructor
public class AdminReportController {

  private final ReportService reportService;

  @GetMapping
  public ApiResponse<PageResponse<AdminReportResponse>> list(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) Long memberId,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @RequestParam(required = false) String keyword) {
    return ApiResponse.success(
        reportService.adminReports(page, size, memberId, startDate, endDate, keyword));
  }

  @GetMapping("/{reportId}")
  public ApiResponse<AdminReportDetailResponse> detail(@PathVariable Long reportId) {
    return ApiResponse.success(reportService.adminReportDetail(reportId));
  }
}
