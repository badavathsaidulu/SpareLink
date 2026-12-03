package com.sparelink.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(nullable = false)
    private Integer rating; // 1 to 5 stars

    @Column(length = 1000)
    private String productReview;

    @Column(length = 1000)
    private String sellerReview;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Review() {}

    public Review(Product product, User seller, User customer, Integer rating, String productReview, String sellerReview) {
        this.product = product;
        this.seller = seller;
        this.customer = customer;
        this.rating = rating;
        this.productReview = productReview;
        this.sellerReview = sellerReview;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public User getSeller() { return seller; }
    public void setSeller(User seller) { this.seller = seller; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getProductReview() { return productReview; }
    public void setProductReview(String productReview) { this.productReview = productReview; }

    public String getSellerReview() { return sellerReview; }
    public void setSellerReview(String sellerReview) { this.sellerReview = sellerReview; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
