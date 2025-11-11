package com.linlom.coms.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.Report;
import com.linlom.coms.domain.Role;
import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.dto.ReportRequest;
import com.linlom.coms.dto.ReportResponse;
import com.linlom.coms.repository.ReportRepository;
import com.linlom.coms.repository.UserRepository;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class ReportServiceTest {

  @Mock private ReportRepository reportRepository;
  @Mock private UserRepository userRepository;
  @Mock private AuditService auditService;

  private ReportService reportService;

  private AutoCloseable closeable;
  private User user;

  @BeforeEach
  void setUp() {
    closeable = MockitoAnnotations.openMocks(this);
    Role role = new Role(RoleType.EMPLOYEE, "普通成员");
    Department department = new Department("唯一部门");
    user = new User();
    user.setId(1L);
    user.setAccount("user01");
    user.setUsername("成员");
    user.setRole(role);
    user.setDepartment(department);

    SecurityContextHolder.clearContext();
    SecurityContextHolder.getContext()
        .setAuthentication(
            new UsernamePasswordAuthenticationToken(
                user.getAccount(),
                null,
                Collections.singleton(() -> "ROLE_" + role.getName())));
    when(userRepository.findByAccount("user01")).thenReturn(Optional.of(user));
    when(reportRepository.findByAuthorAndWeekCountAndYear(any(), anyInt(), anyInt()))
        .thenReturn(Optional.empty());

    reportService = new ReportService(reportRepository, userRepository, new ReportMapper(), auditService);
  }

  @AfterEach
  void tearDown() throws Exception {
    closeable.close();
    SecurityContextHolder.clearContext();
  }

  @Test
  void submitReport_shouldSaveAndReturnResponse() {
    Report saved = new Report();
    saved.setAuthor(user);
    saved.setWeekCount(10);
    saved.setYear(2025);
    when(reportRepository.existsByAuthorAndWeekCountAndYear(any(), anyInt(), anyInt()))
        .thenReturn(false);
    when(reportRepository.save(any())).thenReturn(saved);

    ReportRequest request = new ReportRequest();
    request.setContent("内容");
    ReportResponse response = reportService.submitReport(request);

    verify(reportRepository).save(any());
    verify(auditService).log(eq("SUBMIT_REPORT"), anyString(), contains("第"));
    assertThat(response.isSubmitted()).isTrue();
  }

  @Test
  void submitReport_shouldThrowWhenDuplicate() {
    when(reportRepository.findByAuthorAndWeekCountAndYear(any(), anyInt(), anyInt()))
        .thenReturn(Optional.of(new Report()));

    ReportRequest request = new ReportRequest();
    request.setContent("内容");

    assertThatThrownBy(() -> reportService.submitReport(request))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("本周已提交");
  }
}
