package com.sparelink.dto;

import com.sparelink.model.ReportReason;

public class CreateReportRequest {
    private Long productId;
    private Long reportedSellerId;
    private Long reporterId;
    private ReportReason reason;
    private String details;

    public CreateReportRequest() {}

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getReportedSellerId() { return reportedSellerId; }
    public void setReportedSellerId(Long reportedSellerId) { this.reportedSellerId = reportedSellerId; }

    public Long getReporterId() { return reporterId; }
    public void setReporterId(Long reporterId) { this.reporterId = reporterId; }

    public ReportReason getReason() { return reason; }
    public void setReason(ReportReason reason) { this.reason = reason; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
