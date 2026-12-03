package com.sparelink.dto;

import com.sparelink.model.InquiryType;

public class InquirySendRequest {
    private Long productId;
    private Long senderId;
    private Long recipientId;
    private InquiryType inquiryType = InquiryType.GENERAL;
    private String message;

    public InquirySendRequest() {}

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }

    public Long getRecipientId() { return recipientId; }
    public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }

    public InquiryType getInquiryType() { return inquiryType; }
    public void setInquiryType(InquiryType inquiryType) { this.inquiryType = inquiryType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
