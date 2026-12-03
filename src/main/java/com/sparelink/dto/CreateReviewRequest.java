package com.sparelink.dto;

public class CreateReviewRequest {
    private Long productId;
    private Long customerId;
    private Integer rating;
    private String productReview;
    private String sellerReview;

    public CreateReviewRequest() {}

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getProductReview() { return productReview; }
    public void setProductReview(String productReview) { this.productReview = productReview; }

    public String getSellerReview() { return sellerReview; }
    public void setSellerReview(String sellerReview) { this.sellerReview = sellerReview; }
}
