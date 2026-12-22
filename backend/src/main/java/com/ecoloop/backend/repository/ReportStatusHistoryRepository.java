package com.ecoloop.backend.repository;

import com.ecoloop.backend.entity.ReportStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportStatusHistoryRepository extends JpaRepository<ReportStatusHistory, Long> {
}
