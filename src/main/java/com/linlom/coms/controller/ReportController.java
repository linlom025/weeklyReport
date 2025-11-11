package com.linlom.coms.controller;

import com.linlom.coms.dto.ApiResponse;
import com.linlom.coms.dto.DepartmentReportResponse;
import com.linlom.coms.dto.DepartmentStatsResponse;
import com.linlom.coms.dto.PageResponse;
import com.linlom.coms.dto.ReportRequest;
import com.linlom.coms.dto.ReportResponse;
import com.linlom.coms.dto.ReportSummaryResponse;
import com.linlom.coms.service.ReportService;
import java.time.LocalDate;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

  private final ReportService reportService;

  @GetMapping("/current")
  public ApiResponse<ReportResponse> currentWeek() {
    return ApiResponse.success(reportService.getCurrentWeekReport());
  }

  @GetMapping("/last")
  public ApiResponse<ReportResponse> lastWeek() {
    return ApiResponse.success(reportService.getLastWeekReport());
  }

  @GetMapping("/{reportId}")
  public ApiResponse<ReportResponse> detail(@PathVariable Long reportId) {
    return ApiResponse.success(reportService.getReportDetail(reportId));
  }

  @PostMapping
  public ApiResponse<ReportResponse> submit(@Valid @RequestBody ReportRequest request) {
    return ApiResponse.success(reportService.submitReport(request));
  }

  @GetMapping("/history")
  public ApiResponse<PageResponse<ReportSummaryResponse>> history(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    return ApiResponse.success(reportService.personalHistory(page, size, startDate, endDate));
  }

  @GetMapping("/department")
  @PreAuthorize("hasRole('MANAGER')")
  public ApiResponse<PageResponse<DepartmentReportResponse>> department(
      @RequestParam(required = false) Long memberId,
      @RequestParam(required = false) String memberName,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ApiResponse.success(
        reportService.departmentReports(memberId, memberName, startDate, endDate, page, size));
  }

  @GetMapping("/statistics")
  @PreAuthorize("hasRole('MANAGER')")
  public ApiResponse<DepartmentStatsResponse> departmentStats(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate weekDate) {
    return ApiResponse.success(reportService.departmentStats(weekDate));
  }
}
