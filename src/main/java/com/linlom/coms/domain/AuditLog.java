package com.linlom.coms.domain;

import java.time.Instant;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "audit_logs")
public class AuditLog {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 64)
  private String actorAccount;

  @Column(nullable = false, length = 64)
  private String actorRole;

  @Column(nullable = false, length = 128)
  private String action;

  @Column(length = 512)
  private String target;

  @Column(length = 1024)
  private String detail;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;
}
