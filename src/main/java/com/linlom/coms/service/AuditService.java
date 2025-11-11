package com.linlom.coms.service;

import com.linlom.coms.domain.AuditLog;
import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.repository.AuditLogRepository;
import com.linlom.coms.repository.UserRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

  private final AuditLogRepository auditLogRepository;
  private final UserRepository userRepository;

  @Transactional
  public void log(String action, String target, String detail) {
    AuditLog log = new AuditLog();
    User actor = currentUserOrNull();
    if (actor != null) {
      log.setActorAccount(actor.getAccount());
      log.setActorRole(actor.getRole().getName().name());
    } else {
      log.setActorAccount("anonymous");
      log.setActorRole(RoleType.EMPLOYEE.name());
    }
    log.setAction(action);
    log.setTarget(target);
    log.setDetail(detail);
    auditLogRepository.save(log);
  }

  private User currentUserOrNull() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || authentication.getName() == null) {
      return null;
    }
    return userRepository
        .findByAccount(authentication.getName().toLowerCase(Locale.ROOT))
        .orElse(null);
  }
}
