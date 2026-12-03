package com.sparelink.controller;

import com.sparelink.dto.InquirySendRequest;
import com.sparelink.model.InquiryMessage;
import com.sparelink.service.InquiryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inquiries")
@CrossOrigin(origins = "*")
public class InquiryController {

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @PostMapping
    public ResponseEntity<?> sendMessage(@RequestBody InquirySendRequest req) {
        try {
            InquiryMessage sent = inquiryService.sendMessage(req);
            return ResponseEntity.ok(sent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/conversation")
    public ResponseEntity<List<InquiryMessage>> getConversation(
            @RequestParam Long user1,
            @RequestParam Long user2) {
        return ResponseEntity.ok(inquiryService.getConversation(user1, user2));
    }

    @GetMapping("/inbox/{userId}")
    public ResponseEntity<List<InquiryMessage>> getInbox(@PathVariable Long userId) {
        return ResponseEntity.ok(inquiryService.getReceivedInquiries(userId));
    }

    @GetMapping("/sent/{userId}")
    public ResponseEntity<List<InquiryMessage>> getSent(@PathVariable Long userId) {
        return ResponseEntity.ok(inquiryService.getSentInquiries(userId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        inquiryService.markAsRead(id);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
