package com.sparelink.controller;

import com.sparelink.dto.*;
import com.sparelink.model.Role;
import com.sparelink.model.User;
import com.sparelink.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody OtpRequest req) {
        try {
            String otpCode = authService.sendOtp(req.getMobileNumber());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "OTP sent successfully. Enter " + otpCode + " (or test code 123456).",
                    "otpCode", otpCode,
                    "testOtp", "123456"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(
            @RequestBody OtpVerifyRequest req,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String name) {
        AuthResponse resp = authService.verifyOtp(req.getMobileNumber(), req.getOtpCode(), role, name);
        if (!resp.isSuccess()) {
            return ResponseEntity.badRequest().body(resp);
        }
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/register-shop")
    public ResponseEntity<?> registerShop(@RequestBody ShopRegistrationRequest req) {
        if (req.getMobileNumber() == null || req.getMobileNumber().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number is required"));
        }
        if (req.getShopName() == null || req.getShopName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Workshop / shop name is required"));
        }
        User user = authService.registerShop(req);
        return ResponseEntity.ok(Map.of("success", true, "message", "Shop registered successfully for verification", "user", user));
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return authService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
