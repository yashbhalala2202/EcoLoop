package com.ecoloop.backend.repository;

import java.time.Instant;
import java.util.Optional;

import com.ecoloop.backend.entity.WasteReport;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WasteReportRepository extends JpaRepository<WasteReport, Long> {

    long countByReporterIdAndCreatedAtGreaterThanEqual(Long reporterId, Instant startOfDay);

    Page<WasteReport> findByReporterId(Long reporterId, Pageable pageable);

    Page<WasteReport> findByReporterIdAndStatus(Long reporterId, String status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select report from WasteReport report where report.id = :reportId")
    Optional<WasteReport> findByIdForUpdate(@Param("reportId") Long reportId);

    @Query(value = """
            SELECT u.id AS id, u.full_name AS fullName, u.avatar_url AS avatarUrl
            FROM tasks t
            JOIN users u ON u.id = t.collector_id
            WHERE t.report_id = :reportId
              AND t.status IN ('ACCEPTED', 'ASSIGNED', 'ON_THE_WAY', 'ARRIVED', 'IN_PROGRESS', 'COMPLETED')
            ORDER BY t.updated_at DESC, t.id DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<CollectorSummaryProjection> findAssignedCollectorByReportId(@Param("reportId") Long reportId);
}
