package com.ecoloop.backend.repository;

import java.time.Instant;

import com.ecoloop.backend.entity.WasteReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WasteReportRepository extends JpaRepository<WasteReport, Long> {

    long countByReporterIdAndCreatedAtGreaterThanEqual(Long reporterId, Instant startOfDay);

    Page<WasteReport> findByReporterId(Long reporterId, Pageable pageable);

    Page<WasteReport> findByReporterIdAndStatus(Long reporterId, String status, Pageable pageable);
}
