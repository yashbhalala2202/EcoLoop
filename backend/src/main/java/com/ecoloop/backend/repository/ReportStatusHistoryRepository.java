package com.ecoloop.backend.repository;

import java.util.List;

import com.ecoloop.backend.entity.ReportStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportStatusHistoryRepository extends JpaRepository<ReportStatusHistory, Long> {

    List<ReportStatusHistory> findByReportIdOrderByChangedAtAscIdAsc(Long reportId);
}
