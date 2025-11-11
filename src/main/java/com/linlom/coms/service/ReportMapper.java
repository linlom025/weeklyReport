package com.linlom.coms.service;

import com.linlom.coms.domain.Report;
import com.linlom.coms.dto.DepartmentReportResponse;
import com.linlom.coms.dto.ReportResponse;
import com.linlom.coms.dto.ReportSummaryResponse;
import org.springframework.stereotype.Component;

@Component
public class ReportMapper {

  public ReportResponse toDetail(Report report) {
    return ReportResponse.builder()
        .id(report.getId())
        .content(report.getContent())
        .lastContent(report.getLastContent())
        .weekCount(report.getWeekCount())
        .year(report.getYear())
        .submitted(true)
        .createdAt(report.getCreatedAt())
        .updatedAt(report.getUpdatedAt())
        .authorName(report.getAuthor().getUsername())
        .build();
  }

  public ReportSummaryResponse toSummary(Report report) {
    return ReportSummaryResponse.builder()
        .id(report.getId())
        .weekCount(report.getWeekCount())
        .year(report.getYear())
        .submittedAt(report.getCreatedAt())
        .contentPreview(generatePreview(report.getContent()))
        .build();
  }

  public DepartmentReportResponse toDepartmentResponse(Report report) {
    return DepartmentReportResponse.builder()
        .id(report.getId())
        .authorId(report.getAuthor().getId())
        .authorName(report.getAuthor().getUsername())
        .weekCount(report.getWeekCount())
        .year(report.getYear())
        .submittedAt(report.getCreatedAt())
        .contentPreview(generatePreview(report.getContent()))
        .build();
  }

  public String previewContent(String content) {
    return generatePreview(content);
  }

  private String generatePreview(String content) {
    if (content == null) {
      return "";
    }
    String plain = content.replaceAll("\\<.*?\\>", "");
    return plain.length() > 60 ? plain.substring(0, 60) + "..." : plain;
  }
}
