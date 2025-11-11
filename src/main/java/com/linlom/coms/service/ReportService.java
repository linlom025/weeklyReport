package com.linlom.coms.service;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.Report;
import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.dto.AdminReportDetailResponse;
import com.linlom.coms.dto.AdminReportResponse;
import com.linlom.coms.dto.DepartmentReportResponse;
import com.linlom.coms.dto.DepartmentStatsResponse;
import com.linlom.coms.dto.PageResponse;
import com.linlom.coms.dto.ReportRequest;
import com.linlom.coms.dto.ReportResponse;
import com.linlom.coms.dto.ReportSummaryResponse;
import com.linlom.coms.repository.ReportRepository;
import com.linlom.coms.repository.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

  private final ReportRepository reportRepository;
  private final UserRepository userRepository;
  private final ReportMapper reportMapper;
  private final AuditService auditService;

  private static final WeekFields ISO_WEEK_FIELDS = WeekFields.of(Locale.FRANCE);

  @Transactional(readOnly = true)
  public ReportResponse getCurrentWeekReport() {
    User currentUser = currentUser();
    WeekInfo weekInfo = weekInfo(0);
    return reportRepository
        .findByAuthorAndWeekCountAndYear(currentUser, weekInfo.week, weekInfo.year)
        .map(reportMapper::toDetail)
        .orElse(
            ReportResponse.builder()
                .id(null)
                .content("")
                .lastContent("")
                .weekCount(weekInfo.week)
                .year(weekInfo.year)
                .submitted(false)
                .authorName(currentUser.getUsername())
                .build());
  }

  @Transactional(readOnly = true)
  public ReportResponse getLastWeekReport() {
    User currentUser = currentUser();
    WeekInfo weekInfo = weekInfo(-1);
    return reportRepository
        .findByAuthorAndWeekCountAndYear(currentUser, weekInfo.week, weekInfo.year)
        .map(reportMapper::toDetail)
        .orElse(
            ReportResponse.builder()
                .id(null)
                .content("")
                .lastContent("")
                .weekCount(weekInfo.week)
                .year(weekInfo.year)
                .submitted(false)
                .authorName(currentUser.getUsername())
                .build());
  }

  @Transactional(readOnly = true)
  public ReportResponse getReportDetail(Long reportId) {
    User currentUser = currentUser();
    Report report =
        reportRepository
            .findById(reportId)
            .orElseThrow(() -> new IllegalStateException("周报不存在"));
    boolean isOwner = report.getAuthor().getId().equals(currentUser.getId());
    boolean isManager = currentUser.getRole().getName() == RoleType.MANAGER;
    if (!isOwner && !isManager) {
      throw new IllegalStateException("无权查看该周报");
    }
    return reportMapper.toDetail(report);
  }

  @Transactional
  public ReportResponse submitReport(ReportRequest request) {
    User currentUser = currentUser();
    WeekInfo weekInfo = weekInfo(0);
    Optional<Report> existing =
        reportRepository.findByAuthorAndWeekCountAndYear(
            currentUser, weekInfo.week, weekInfo.year);
    if (existing.isPresent() && !request.isOverwrite()) {
      throw new IllegalStateException("本周已提交周报，确认覆盖请重试");
    }
    Report report = existing.orElseGet(Report::new);
    report.setAuthor(currentUser);
    report.setContent(request.getContent());
    report.setLastContent(request.getLastContent());
    report.setWeekCount(weekInfo.week);
    report.setYear(weekInfo.year);
    Report saved = reportRepository.save(report);
    auditService.log(
        existing.isPresent() ? "OVERWRITE_REPORT" : "SUBMIT_REPORT",
        String.valueOf(saved.getId()),
        (existing.isPresent() ? "覆盖" : "提交") + "第" + saved.getWeekCount() + "周周报");
    return reportMapper.toDetail(saved);
  }

  @Transactional(readOnly = true)
  public PageResponse<ReportSummaryResponse> personalHistory(
      int page, int size, LocalDate startDate, LocalDate endDate) {
    User currentUser = currentUser();
    Instant start = toStartInstant(startDate);
    Instant end = toEndInstant(endDate);
    Page<Report> pageData =
        reportRepository.findPersonalHistory(
            currentUser, start, end, PageRequest.of(page, size));
    return toPageResponse(pageData, reportMapper::toSummary);
  }

  @Transactional(readOnly = true)
  public PageResponse<DepartmentReportResponse> departmentReports(
      Long memberId, String memberName, LocalDate startDate, LocalDate endDate, int page, int size) {
    User manager = currentUser();
    if (manager.getRole().getName() != RoleType.MANAGER) {
      throw new IllegalStateException("仅系统管理员可查看部门周报");
    }
    Department department = manager.getDepartment();
    Instant start = toStartInstant(startDate);
    Instant end = toEndInstant(endDate);
    String normalizedMemberName =
        (memberName == null || memberName.trim().isEmpty())
            ? null
            : "%" + memberName.trim().toLowerCase(Locale.ROOT) + "%";
    Page<Report> pageData =
        reportRepository.findDepartmentReports(
            department, memberId, normalizedMemberName, start, end, PageRequest.of(page, size));
    return toPageResponse(pageData, reportMapper::toDepartmentResponse);
  }

  @Transactional(readOnly = true)
  public DepartmentStatsResponse departmentStats(LocalDate weekDate) {
    User manager = currentUser();
    if (manager.getRole().getName() != RoleType.MANAGER) {
      throw new IllegalStateException("仅系统管理员可查看部门统计");
    }
    Department department = manager.getDepartment();

    WeekInfo targetWeek = weekDate == null ? weekInfo(0) : weekInfoByDate(weekDate);

    List<User> departmentUsers =
        userRepository.findAllByDepartment(department).stream()
            .filter(User::isEnabled)
            .filter(user -> user.getRole().getName() != RoleType.QUIT)
            .collect(Collectors.toList());

    List<Report> submittedReports =
        reportRepository.findByAuthorDepartmentAndWeekCountAndYear(
            department, targetWeek.week, targetWeek.year);

    Set<Long> submittedUserIds =
        submittedReports.stream()
            .map(report -> report.getAuthor().getId())
            .collect(Collectors.toSet());

    List<DepartmentStatsResponse.Item> submittedItems =
        submittedReports.stream()
            .map(
                report ->
                    new DepartmentStatsResponse.Item(
                        report.getAuthor().getId(),
                        report.getAuthor().getUsername(),
                        report.getWeekCount(),
                        report.getYear(),
                        report.getCreatedAt(),
                        reportMapper.previewContent(report.getContent())))
            .collect(Collectors.toList());

    List<DepartmentStatsResponse.PendingItem> pendingItems = new ArrayList<>();
    for (User user : departmentUsers) {
      if (!submittedUserIds.contains(user.getId())) {
        pendingItems.add(
            new DepartmentStatsResponse.PendingItem(
                user.getId(), user.getUsername(), targetWeek.week, targetWeek.year));
      }
    }

    return new DepartmentStatsResponse(
        targetWeek.week, targetWeek.year, submittedItems, pendingItems);
  }

  @Transactional(readOnly = true)
  public PageResponse<AdminReportResponse> adminReports(
      int page,
      int size,
      Long memberId,
      LocalDate startDate,
      LocalDate endDate,
      String keyword) {
    enforceManager();
    Instant start = toStartInstant(startDate);
    Instant end = toEndInstant(endDate);
    String normalizedKeyword =
        (keyword == null || keyword.trim().isEmpty())
            ? null
            : "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
    Page<Report> data =
        reportRepository.findAdminReports(
            memberId, start, end, normalizedKeyword, PageRequest.of(page, size));
    return toPageResponse(
        data,
        report ->
            AdminReportResponse.builder()
                .id(report.getId())
                .authorId(report.getAuthor().getId())
                .authorName(report.getAuthor().getUsername())
                .weekCount(report.getWeekCount())
                .year(report.getYear())
                .submittedAt(report.getCreatedAt())
                .summary(reportMapper.previewContent(report.getContent()))
                .build());
  }

  @Transactional(readOnly = true)
  public AdminReportDetailResponse adminReportDetail(Long reportId) {
    enforceManager();
    Report report =
        reportRepository
            .findById(reportId)
            .orElseThrow(() -> new IllegalStateException("周报不存在"));
    return AdminReportDetailResponse.builder()
        .id(report.getId())
        .authorId(report.getAuthor().getId())
        .authorName(report.getAuthor().getUsername())
        .weekCount(report.getWeekCount())
        .year(report.getYear())
        .submittedAt(report.getCreatedAt())
        .content(report.getContent())
        .lastContent(report.getLastContent())
        .build();
  }

  private <T> PageResponse<T> toPageResponse(
      Page<Report> page, Function<Report, T> mapperFunction) {
    return PageResponse.of(
        page.getContent().stream().map(mapperFunction).collect(Collectors.toList()),
        page.getTotalElements(),
        page.getNumber(),
        page.getSize());
  }

  private Instant toStartInstant(LocalDate date) {
    if (date == null) {
      return null;
    }
    return date.atStartOfDay(ZoneId.systemDefault()).toInstant();
  }

  private Instant toEndInstant(LocalDate date) {
    if (date == null) {
      return null;
    }
    return date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().minusMillis(1);
  }

  private WeekInfo weekInfo(int weekOffset) {
    LocalDate date = LocalDate.now().plusWeeks(weekOffset);
    int week = date.get(ISO_WEEK_FIELDS.weekOfWeekBasedYear());
    int year = date.get(ISO_WEEK_FIELDS.weekBasedYear());
    return new WeekInfo(week, year, date);
  }

  private WeekInfo weekInfoByDate(LocalDate date) {
    int week = date.get(ISO_WEEK_FIELDS.weekOfWeekBasedYear());
    int year = date.get(ISO_WEEK_FIELDS.weekBasedYear());
    return new WeekInfo(week, year, date);
  }

  private User currentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) {
      throw new IllegalStateException("未登录");
    }
    String account = authentication.getName();
    Optional<User> userOptional = userRepository.findByAccount(account.toLowerCase());
    return userOptional.orElseThrow(() -> new IllegalStateException("账号不存在"));
  }

  private void enforceManager() {
    User user = currentUser();
    if (user.getRole().getName() != RoleType.MANAGER) {
      throw new IllegalStateException("仅系统管理员可执行此操作");
    }
  }

  private static class WeekInfo {
    private final int week;
    private final int year;
    private final LocalDate localDate;

    WeekInfo(int week, int year, LocalDate localDate) {
      this.week = week;
      this.year = year;
      this.localDate = localDate;
    }
  }
}
