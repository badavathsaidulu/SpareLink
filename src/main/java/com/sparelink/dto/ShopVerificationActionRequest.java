package com.sparelink.dto;

import com.sparelink.model.VerificationStatus;

public class ShopVerificationActionRequest {
    private VerificationStatus status; // VERIFIED, REJECTED
    private String adminNotes;

    public ShopVerificationActionRequest() {}

    public VerificationStatus getStatus() { return status; }
    public void setStatus(VerificationStatus status) { this.status = status; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
}
