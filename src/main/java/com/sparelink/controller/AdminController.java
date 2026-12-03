package com.sparelink.controller;

import com.sparelink.dto.ShopRegistrationRequest;
import com.sparelink.dto.ShopVerificationActionRequest;
import com.sparelink.model.*;
import com.sparelink.repository.OrderRepository;
import com.sparelink.repository.UserRepository;
import com.sparelink.service.AdminService;
import com.sparelink.service.OrderService;
import com.sparelink.service.ProductService;
import com.sparelink.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;
    private final ReportService reportService;
    private final UserRepository userRepository;
    private final ProductService productService;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public AdminController(AdminService adminService,
                           ReportService reportService,
                           UserRepository userRepository,
                           ProductService productService,
                           OrderRepository orderRepository,
                           OrderService orderService) {
        this.adminService = adminService;
        this.reportService = reportService;
        this.userRepository = userRepository;
        this.productService = productService;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    private boolean isAdmin(Long actorId) {
        if (actorId == null) return false;
        return userRepository.findById(actorId)
                .map(u -> u.getRole() == Role.ADMIN && u.getAccountStatus() != AccountStatus.SUSPENDED)
                .orElse(false);
    }

    private ResponseEntity<Map<String, String>> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Admin permission required for this action"));
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics(@RequestHeader(value = "X-Actor-Id", required = false) Long actorId) {
        if (!isAdmin(actorId)) return forbidden();
        return ResponseEntity.ok(adminService.getPlatformAnalytics());
    }

    @GetMapping("/pending-shops")
    public ResponseEntity<?> getPendingShops(@RequestHeader(value = "X-Actor-Id", required = false) Long actorId) {
        if (!isAdmin(actorId)) return forbidden();
        return ResponseEntity.ok(userRepository.findByVerificationStatus(VerificationStatus.PENDING));
    }

    @GetMapping("/all-shops")
    public ResponseEntity<?> getAllShops(@RequestHeader(value = "X-Actor-Id", required = false) Long actorId) {
        if (!isAdmin(actorId)) return forbidden();
        List<User> result = new ArrayList<>(userRepository.findByRole(Role.GARAGE_OWNER));
        result.addAll(userRepository.findByRole(Role.MOBILE_REPAIR_OWNER));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestHeader(value = "X-Actor-Id", required = false) Long actorId) {
        if (!isAdmin(actorId)) return forbidden();
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(
            @RequestHeader(value = "X-Actor-Id", required = false) Long actorId,
            @RequestParam(required = false, defaultValue = "PENDING") VerificationStatus verificationStatus,
            @RequestBody ShopRegistrationRequest req) {
        if (!isAdmin(actorId)) return forbidden();
        try {
            return ResponseEntity.ok(adminService.createUserByAdmin(req, verificationStatus));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/listings")
    public ResponseEntity<?> getAllListings(@RequestHeader(value = "X-Actor-Id", required = false) Long actorId) {
        if (!isAdmin(actorId)) return forbidden();
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders(@RequestHeader(value = "X-Actor-Id", required = false) Long actorId) {
        if (!isAdmin(actorId)) return forbidden();
        return ResponseEntity.ok(orderRepository.findAll());
    }

    @PatchMapping("/order/{orderId}/status")
    public ResponseEntity<?> updateOrderStatusAsAdmin(
            @RequestHeader(value = "X-Actor-Id", required = false) Long actorId,
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {
        if (!isAdmin(actorId)) return forbidden();
        try {
            return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/verify-shop/{userId}")
    public ResponseEntity<?> verifyShop(
            @RequestHeader(value = "X-Actor-Id", required = false) Long actorId,
            @PathVariable Long userId,
            @RequestBody ShopVerificationActionRequest req) {
        if (!isAdmin(actorId)) return forbidden();
        try {
            User user = adminService.verifyShop(userId, req.getStatus(), req.getAdminNotes());
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/user/{userId}/account-status")
    public ResponseEntity<?> updateAccountStatus(
            @RequestHeader(value = "X-Actor-Id", required = false) Long actorId,
            @PathVariable Long userId,
            @RequestParam AccountStatus status,
            @RequestParam(required = false, defaultValue = "Administrative action") String reason) {
        if (!isAdmin(actorId)) return forbidden();
        try {
            User user = adminService.updateAccountStatus(userId, status, reason);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/product/{productId}/moderate")
    public ResponseEntity<?> moderateListing(
            @RequestHeader(value = "X-Actor-Id", required = false) Long actorId,
            @PathVariable Long productId,
            @RequestParam ProductStatus status,
            @RequestParam(required = false, defaultValue = "Content moderation policy") String reason) {
        if (!isAdmin(actorId)) return forbidden();
        try {
            Product product = adminService.moderateListing(productId, status, reason);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/reports")
    public ResponseEntity<?> getReports(@RequestHeader(value = "X-Actor-Id", required = false) Long actorId) {
        if (!isAdmin(actorId)) return forbidden();
        return ResponseEntity.ok(reportService.getAllReports());
    }

    @PatchMapping("/report/{reportId}/resolve")
    public ResponseEntity<?> resolveReport(
            @RequestHeader(value = "X-Actor-Id", required = false) Long actorId,
            @PathVariable Long reportId,
            @RequestParam ReportStatus status,
            @RequestParam(required = false, defaultValue = "Reviewed by administrator") String adminNotes) {
        if (!isAdmin(actorId)) return forbidden();
        try {
            Report report = adminService.resolveReport(reportId, status, adminNotes);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
