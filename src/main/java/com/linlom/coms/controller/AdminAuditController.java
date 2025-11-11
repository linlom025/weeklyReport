package com.linlom.coms.controller;

import com.linlom.coms.dto.ApiResponse;
import com.linlom.coms.dto.AuditLogResponse;
import com.linlom.coms.dto.PageResponse;
import com.linlom.coms.service.AuditQueryService;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audits")
@PreAuthorize("hasRole('MANAGER')")
@RequiredArgsConstructor
public class AdminAuditController {

  private final AuditQueryService auditQueryService;

  @GetMapping
  public ApiResponse<PageResponse<AuditLogResponse>> list(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String actorAccount,
      @RequestParam(required = false) String action,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    return ApiResponse.success(
        auditQueryService.page(page, size, actorAccount, action, startDate, endDate));
  }
}
