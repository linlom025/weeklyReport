package com.linlom.coms.service;

import com.linlom.coms.domain.AuditLog;
import com.linlom.coms.dto.AuditLogResponse;
import com.linlom.coms.dto.PageResponse;
import com.linlom.coms.repository.AuditLogRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditQueryService {

  private final AuditLogRepository auditLogRepository;

  @Transactional(readOnly = true)
  public PageResponse<AuditLogResponse> page(
      int page,
      int size,
      String actorAccount,
      String action,
      LocalDate startDate,
      LocalDate endDate) {
    Page<AuditLog> result =
        auditLogRepository.search(
            actorAccount == null || actorAccount.isEmpty()
                ? null
                : "%" + actorAccount.trim().toLowerCase() + "%",
            action == null || action.isEmpty() ? null : action,
            startDate == null
                ? null
                : startDate.atStartOfDay(ZoneId.systemDefault()).toInstant(),
            endDate == null
                ? null
                : endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant(),
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    return PageResponse.of(
        result.getContent().stream()
            .map(
                log ->
                    new AuditLogResponse(
                        log.getId(),
                        log.getActorAccount(),
                        log.getActorRole(),
                        log.getAction(),
                        log.getTarget(),
                        log.getDetail(),
                        log.getCreatedAt()))
            .collect(Collectors.toList()),
        result.getTotalElements(),
        result.getNumber(),
        result.getSize());
  }
}
