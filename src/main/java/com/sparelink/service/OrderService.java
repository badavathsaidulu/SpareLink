package com.sparelink.service;

import com.sparelink.dto.CreateOrderRequest;
import com.sparelink.model.*;
import com.sparelink.repository.NotificationRepository;
import com.sparelink.repository.OrderRepository;
import com.sparelink.repository.ProductRepository;
import com.sparelink.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository,
                        NotificationRepository notificationRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest req) {
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        User customer = userRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new RuntimeException("This listing is currently unavailable for purchase (" + product.getStatus().name() + ")");
        }
        if (product.getSeller() != null && product.getSeller().getId().equals(customer.getId())) {
            throw new RuntimeException("Sellers cannot purchase their own listing");
        }

        int qty = req.getQuantity() != null && req.getQuantity() > 0 ? req.getQuantity() : 1;
        if (product.getQuantity() < qty) {
            throw new RuntimeException("Insufficient stock available");
        }

        // Deduct inventory
        product.setQuantity(product.getQuantity() - qty);
        if (product.getQuantity() == 0) {
            product.setStatus(ProductStatus.SOLD_OUT);
        }
        productRepository.save(product);

        Order order = new Order();
        order.setOrderNumber("SP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setCustomer(customer);
        order.setProduct(product);
        order.setSeller(product.getSeller());
        order.setQuantity(qty);
        order.setUnitPrice(product.getPrice());
        order.setTotalAmount(product.getPrice() * qty);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setDeliveryMethod(req.getDeliveryMethod() != null ? req.getDeliveryMethod() : DeliveryMethod.STORE_PICKUP);
        order.setShippingAddress(req.getShippingAddress());
        order.setNotes(req.getNotes());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        // Notify seller
        notificationRepository.save(new Notification(
                product.getSeller(),
                "New Order Received: " + order.getOrderNumber(),
                customer.getName() + " purchased " + qty + "x " + product.getTitle(),
                "/orders/" + savedOrder.getId(),
                NotificationType.ORDER_UPDATE
        ));

        // Notify customer
        notificationRepository.save(new Notification(
                customer,
                "Order Placed: " + order.getOrderNumber(),
                "Your order for " + product.getTitle() + " has been confirmed.",
                "/orders/" + savedOrder.getId(),
                NotificationType.ORDER_UPDATE
        ));

        return savedOrder;
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderStatus previousStatus = order.getStatus();
        if (previousStatus == OrderStatus.CANCELLED) {
            throw new RuntimeException("Cancelled orders cannot be modified");
        }
        if (previousStatus == OrderStatus.COMPLETED && status != OrderStatus.COMPLETED) {
            throw new RuntimeException("Completed orders cannot be reverted");
        }

        if (status == OrderStatus.CANCELLED && previousStatus != OrderStatus.CANCELLED) {
            Product product = order.getProduct();
            if (product != null) {
                int currentQty = product.getQuantity() != null ? product.getQuantity() : 0;
                product.setQuantity(currentQty + order.getQuantity());
                if (product.getStatus() == ProductStatus.SOLD_OUT && product.getQuantity() > 0) {
                    product.setStatus(ProductStatus.ACTIVE);
                }
                productRepository.save(product);
            }
        }

        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        Order saved = orderRepository.save(order);

        notificationRepository.save(new Notification(
                order.getCustomer(),
                "Order Status Updated: " + order.getOrderNumber(),
                "Your order status is now: " + status.name(),
                "/orders/" + order.getId(),
                NotificationType.ORDER_UPDATE
        ));

        if (status == OrderStatus.CANCELLED && order.getSeller() != null) {
            notificationRepository.save(new Notification(
                    order.getSeller(),
                    "Order Cancelled: " + order.getOrderNumber(),
                    "Order for " + order.getProduct().getTitle() + " was cancelled and stock has been restored.",
                    "/orders/" + order.getId(),
                    NotificationType.ORDER_UPDATE
            ));
        }

        return saved;
    }

    public List<Order> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public List<Order> getSellerOrders(Long sellerId) {
        return orderRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
    }
}
