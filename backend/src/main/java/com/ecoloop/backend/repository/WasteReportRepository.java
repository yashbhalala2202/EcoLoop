package com.ecoloop.backend.repository;

import java.time.Instant;

import com.ecoloop.backend.entity.WasteReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WasteReportRepository extends JpaRepository<WasteReport, Long> {

    long countByReporterIdAndCreatedAtGreaterThanEqual(Long reporterId, Instant startOfDay);
}
