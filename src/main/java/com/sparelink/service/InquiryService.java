package com.sparelink.service;

import com.sparelink.dto.InquirySendRequest;
import com.sparelink.model.*;
import com.sparelink.repository.InquiryRepository;
import com.sparelink.repository.NotificationRepository;
import com.sparelink.repository.ProductRepository;
import com.sparelink.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public InquiryService(InquiryRepository inquiryRepository,
                          ProductRepository productRepository,
                          UserRepository userRepository,
                          NotificationRepository notificationRepository) {
        this.inquiryRepository = inquiryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public InquiryMessage sendMessage(InquirySendRequest req) {
        if (req.getMessage() == null || req.getMessage().isBlank()) {
            throw new RuntimeException("Message cannot be empty");
        }
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        User sender = userRepository.findById(req.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User recipient = userRepository.findById(req.getRecipientId())
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        if (sender.getId().equals(recipient.getId())) {
            throw new RuntimeException("Sender and recipient cannot be the same user");
        }

        InquiryMessage msg = new InquiryMessage(
                product,
                sender,
                recipient,
                req.getInquiryType() != null ? req.getInquiryType() : InquiryType.GENERAL,
                req.getMessage().trim()
        );

        InquiryMessage saved = inquiryRepository.save(msg);

        // Send alert notification to recipient
        Notification notif = new Notification(
                recipient,
                "New Inquiry on " + product.getTitle(),
                sender.getName() + ": \"" + req.getMessage() + "\"",
                "/inquiries?productId=" + product.getId(),
                NotificationType.INQUIRY_RECEIVED
        );
        notificationRepository.save(notif);

        return saved;
    }

    public List<InquiryMessage> getConversation(Long userId1, Long userId2) {
        return inquiryRepository.findConversation(userId1, userId2);
    }

    public List<InquiryMessage> getReceivedInquiries(Long userId) {
        return inquiryRepository.findByRecipientIdOrderByCreatedAtDesc(userId);
    }

    public List<InquiryMessage> getSentInquiries(Long userId) {
        return inquiryRepository.findBySenderIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void markAsRead(Long messageId) {
        inquiryRepository.findById(messageId).ifPresent(msg -> {
            msg.setRead(true);
            inquiryRepository.save(msg);
        });
    }
}
