package com.sparelink.service;

import com.sparelink.model.*;
import com.sparelink.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ReportRepository reportRepository;
    private final OrderRepository orderRepository;
    private final NotificationRepository notificationRepository;

    public AdminService(UserRepository userRepository,
                        ProductRepository productRepository,
                        ReportRepository reportRepository,
                        OrderRepository orderRepository,
                        NotificationRepository notificationRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.reportRepository = reportRepository;
        this.orderRepository = orderRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public User createUserByAdmin(com.sparelink.dto.ShopRegistrationRequest req, VerificationStatus initialVerification) {
        if (req.getMobileNumber() == null || req.getMobileNumber().isBlank()) {
            throw new RuntimeException("Mobile number is required");
        }
        String normalized = req.getMobileNumber().trim().replaceAll("[\\s\\-()]", "");
        if (normalized.matches("^[6-9]\\d{9}$")) {
            normalized = "+91" + normalized;
        } else if (normalized.matches("^91[6-9]\\d{9}$")) {
            normalized = "+" + normalized;
        }
        if (userRepository.findByMobileNumber(normalized).isPresent()) {
            throw new RuntimeException("A user with this mobile number already exists");
        }

        Role role = (req.getRole() != null && req.getRole() != Role.ADMIN) ? req.getRole() : Role.CUSTOMER;
        User user = new User(normalized, req.getName() != null && !req.getName().isBlank() ? req.getName().trim() : "Customer", role);
        user.setEmail(req.getEmail());
        user.setCity(req.getCity());
        user.setAddress(req.getAddress());
        user.setState(req.getState());
        user.setPincode(req.getPincode());
        user.setShopName(req.getShopName());
        user.setShopDescription(req.getShopDescription());
        user.setSectionType(req.getSectionType());
        user.setVerificationStatus(initialVerification != null ? initialVerification : VerificationStatus.PENDING);
        user.setAccountStatus(AccountStatus.ACTIVE);
        User saved = userRepository.save(user);

        notificationRepository.save(new Notification(
                saved,
                "Account Created by Admin",
                "Welcome to Spare Connect! Your account status is currently: " + saved.getVerificationStatus().name(),
                "/dashboard",
                NotificationType.SYSTEM
        ));
        return saved;
    }

    @Transactional
    public User verifyShop(Long userId, VerificationStatus status, String adminNotes) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setVerificationStatus(status);
        User saved = userRepository.save(user);

        String targetLabel = (user.getShopName() != null && !user.getShopName().isBlank())
                ? "Your workshop '" + user.getShopName() + "'"
                : "Your Spare Connect account";

        String title = status == VerificationStatus.VERIFIED
                ? "Account Accepted & Verified! \u2705"
                : status == VerificationStatus.REJECTED ? "Account Verification Rejected" : "Verification Status Updated";
        String msg = status == VerificationStatus.VERIFIED
                ? targetLabel + " has been accepted and verified by the Spare Connect Admin."
                : targetLabel + " verification was marked " + status.name() + ". " + (adminNotes != null ? adminNotes : "");

        String link = (user.getRole() == Role.CUSTOMER) ? "/dashboard" : "/dashboard/seller";
        notificationRepository.save(new Notification(user, title, msg, link, NotificationType.VERIFICATION_UPDATE));
        return saved;
    }

    @Transactional
    public User updateAccountStatus(Long userId, AccountStatus status, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setAccountStatus(status);
        User saved = userRepository.save(user);

        if (status == AccountStatus.SUSPENDED) {
            // Hide active listings of suspended seller
            List<Product> listings = productRepository.findBySellerId(user.getId());
            for (Product p : listings) {
                p.setStatus(ProductStatus.REMOVED_BY_ADMIN);
                productRepository.save(p);
            }
        }

        notificationRepository.save(new Notification(
                user,
                "Account Status Notice: " + status.name(),
                "Your account status is now " + status.name() + ". Reason: " + reason,
                "/dashboard",
                NotificationType.SYSTEM
        ));

        return saved;
    }

    @Transactional
    public Product moderateListing(Long productId, ProductStatus status, String reason) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        p.setStatus(status);
        Product saved = productRepository.save(p);

        notificationRepository.save(new Notification(
                p.getSeller(),
                "Listing Moderation: " + p.getTitle(),
                "Your listing status was changed to " + status.name() + ". Reason: " + reason,
                "/dashboard/seller",
                NotificationType.SYSTEM
        ));

        return saved;
    }

    @Transactional
    public Report resolveReport(Long reportId, ReportStatus status, String adminNotes) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        report.setStatus(status);
        report.setAdminActionNotes(adminNotes);
        report.setResolvedAt(LocalDateTime.now());
        Report savedReport = reportRepository.save(report);

        Product reportedProduct = report.getProduct();
        if (reportedProduct != null) {
            if (status == ReportStatus.RESOLVED_REMOVED) {
                reportedProduct.setStatus(ProductStatus.REMOVED_BY_ADMIN);
                productRepository.save(reportedProduct);

                if (reportedProduct.getSeller() != null) {
                    notificationRepository.save(new Notification(
                            reportedProduct.getSeller(),
                            "Listing Removed After Report: " + reportedProduct.getTitle(),
                            "An admin resolved a report against your listing and removed it. Notes: "
                                    + (adminNotes != null ? adminNotes : "Policy violation"),
                            "/dashboard/seller",
                            NotificationType.SYSTEM
                    ));
                }
            } else if (status == ReportStatus.DISMISSED && reportedProduct.getStatus() == ProductStatus.FLAGGED) {
                reportedProduct.setStatus(reportedProduct.getQuantity() != null && reportedProduct.getQuantity() > 0
                        ? ProductStatus.ACTIVE
                        : ProductStatus.SOLD_OUT);
                productRepository.save(reportedProduct);
            }
        }

        if (report.getReporter() != null) {
            notificationRepository.save(new Notification(
                    report.getReporter(),
                    "Report Update: " + (reportedProduct != null ? reportedProduct.getTitle() : "Seller Report"),
                    "Your report status is now " + status.name() + ". "
                            + (adminNotes != null ? adminNotes : ""),
                    "/dashboard",
                    NotificationType.SYSTEM
            ));
        }

        return savedReport;
    }

    public Map<String, Object> getPlatformAnalytics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("garageOwners", userRepository.findByRole(Role.GARAGE_OWNER).size());
        stats.put("mobileRepairOwners", userRepository.findByRole(Role.MOBILE_REPAIR_OWNER).size());
        stats.put("customers", userRepository.findByRole(Role.CUSTOMER).size());
        stats.put("activeListings", productRepository.countByStatus(ProductStatus.ACTIVE));
        stats.put("soldListings", productRepository.countByStatus(ProductStatus.SOLD_OUT));
        stats.put("totalOrders", orderRepository.count());
        stats.put("openReports", reportRepository.countByStatus(ReportStatus.OPEN));
        return stats;
    }
}
