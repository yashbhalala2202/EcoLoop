package com.ecoloop.backend.repository;

import java.util.List;

import com.ecoloop.backend.entity.ReportImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportImageRepository extends JpaRepository<ReportImage, Long> {

    List<ReportImage> findByReportIdOrderBySortOrderAsc(Long reportId);

    List<ReportImage> findByReportIdInOrderByReportIdAscSortOrderAsc(List<Long> reportIds);
}
