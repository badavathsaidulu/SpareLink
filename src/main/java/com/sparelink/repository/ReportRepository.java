package com.sparelink.repository;

import com.sparelink.model.Report;
import com.sparelink.model.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByStatusOrderByCreatedAtDesc(ReportStatus status);
    List<Report> findByReportedSellerIdOrderByCreatedAtDesc(Long sellerId);
    List<Report> findByProductIdOrderByCreatedAtDesc(Long productId);
    long countByStatus(ReportStatus status);
}
