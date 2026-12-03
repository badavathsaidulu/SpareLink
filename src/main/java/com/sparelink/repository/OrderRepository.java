package com.sparelink.repository;

import com.sparelink.model.Order;
import com.sparelink.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Order> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
    Optional<Order> findByOrderNumber(String orderNumber);
    long countByStatus(OrderStatus status);
}
