package com.linlom.coms.repository;

import com.linlom.coms.domain.Department;
import com.linlom.coms.domain.Report;
import com.linlom.coms.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportRepository extends JpaRepository<Report, Long> {

  Optional<Report> findByAuthorAndWeekCountAndYear(User author, int weekCount, int year);

  boolean existsByAuthorAndWeekCountAndYear(User author, int weekCount, int year);

  Optional<Report> findTopByAuthorOrderByCreatedAtDesc(User author);

  @Query(
      "select r from Report r "
          + "where r.author = :author "
          + "and (:start is null or r.createdAt >= :start) "
          + "and (:end is null or r.createdAt <= :end) "
          + "order by r.createdAt desc")
  Page<Report> findPersonalHistory(
      @Param("author") User author,
      @Param("start") Instant start,
      @Param("end") Instant end,
      Pageable pageable);

  List<Report> findByAuthorDepartmentAndWeekCountAndYear(
      Department department, int weekCount, int year);

  @Query(
      "select r from Report r "
          + "where r.author.department = :department "
          + "and (:memberId is null or r.author.id = :memberId) "
          + "and (:memberName is null or lower(r.author.username) like :memberName) "
          + "and (:start is null or r.createdAt >= :start) "
          + "and (:end is null or r.createdAt <= :end) "
          + "order by r.createdAt desc")
  Page<Report> findDepartmentReports(
      @Param("department") Department department,
      @Param("memberId") Long memberId,
      @Param("memberName") String memberName,
      @Param("start") Instant start,
      @Param("end") Instant end,
      Pageable pageable);

  @Query(
      "select r from Report r "
          + "where (:authorId is null or r.author.id = :authorId) "
          + "and (:start is null or r.createdAt >= :start) "
          + "and (:end is null or r.createdAt <= :end) "
          + "and (:keyword is null or lower(r.author.username) like :keyword or lower(r.content) like :keyword) "
          + "order by r.createdAt desc")
  Page<Report> findAdminReports(
      @Param("authorId") Long authorId,
      @Param("start") Instant start,
      @Param("end") Instant end,
      @Param("keyword") String keyword,
      Pageable pageable);
}
