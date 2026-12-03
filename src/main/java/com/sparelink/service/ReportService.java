package com.sparelink.service;

import com.sparelink.dto.CreateReportRequest;
import com.sparelink.model.*;
import com.sparelink.repository.NotificationRepository;
import com.sparelink.repository.ProductRepository;
import com.sparelink.repository.ReportRepository;
import com.sparelink.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public ReportService(ReportRepository reportRepository,
                         ProductRepository productRepository,
                         UserRepository userRepository,
                         NotificationRepository notificationRepository) {
        this.reportRepository = reportRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public Report submitReport(CreateReportRequest req) {
        User reporter = userRepository.findById(req.getReporterId())
                .orElseThrow(() -> new RuntimeException("Reporter user not found"));

        Product product = null;
        if (req.getProductId() != null) {
            product = productRepository.findById(req.getProductId()).orElse(null);
        }

        User seller = null;
        if (req.getReportedSellerId() != null) {
            seller = userRepository.findById(req.getReportedSellerId()).orElse(null);
        } else if (product != null) {
            seller = product.getSeller();
        }

        Report report = new Report(product, seller, reporter, req.getReason(), req.getDetails());
        Report saved = reportRepository.save(report);

        // Flag product if fake or damaged reported
        if (product != null && (req.getReason() == ReportReason.FAKE_LISTING || req.getReason() == ReportReason.DAMAGED_PRODUCT)) {
            product.setStatus(ProductStatus.FLAGGED);
            productRepository.save(product);
        }

        return saved;
    }

    public List<Report> getOpenReports() {
        return reportRepository.findByStatusOrderByCreatedAtDesc(ReportStatus.OPEN);
    }

    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }
}
