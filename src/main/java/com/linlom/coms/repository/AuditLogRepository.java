package com.linlom.coms.repository;

import com.linlom.coms.domain.AuditLog;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

  @Query(
      "select a from AuditLog a "
          + "where (:account is null or lower(a.actorAccount) like :account) "
          + "and (:action is null or a.action = :action) "
          + "and (:startTime is null or a.createdAt >= :startTime) "
          + "and (:endTime is null or a.createdAt <= :endTime)")
  Page<AuditLog> search(
      @Param("account") String account,
      @Param("action") String action,
      @Param("startTime") Instant startTime,
      @Param("endTime") Instant endTime,
      Pageable pageable);
}
