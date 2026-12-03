package com.sparelink.service;

import com.sparelink.dto.CreateProductRequest;
import com.sparelink.dto.ProductFilterCriteria;
import com.sparelink.model.*;
import com.sparelink.repository.NotificationRepository;
import com.sparelink.repository.ProductRepository;
import com.sparelink.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public ProductService(ProductRepository productRepository,
                          UserRepository userRepository,
                          NotificationRepository notificationRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public Product createProduct(CreateProductRequest req) {
        if (req.getSellerId() == null) {
            throw new RuntimeException("Seller ID is required");
        }
        if (req.getTitle() == null || req.getTitle().isBlank()) {
            throw new RuntimeException("Product title is required");
        }
        if (req.getSection() == null) {
            throw new RuntimeException("Section (AUTOMOTIVE or ELECTRONIC) is required");
        }
        if (req.getPrice() == null || req.getPrice() <= 0) {
            throw new RuntimeException("Price must be greater than zero");
        }

        User seller = userRepository.findById(req.getSellerId())
                .orElseThrow(() -> new RuntimeException("Seller not found with ID: " + req.getSellerId()));

        if (seller.getAccountStatus() == AccountStatus.SUSPENDED) {
            throw new RuntimeException("Seller account is suspended and cannot create listings");
        }

        Product product = new Product();
        product.setTitle(req.getTitle().trim());
        product.setSection(req.getSection());
        product.setModuleType(req.getModuleType() != null ? req.getModuleType() : ModuleType.SPARE_PART);
        product.setCategory(req.getCategory() != null && !req.getCategory().isBlank() ? req.getCategory().trim() : "General Spare Parts");
        product.setBrand(req.getBrand() != null && !req.getBrand().isBlank() ? req.getBrand().trim() : "OEM");
        product.setModelCompatibility(req.getModelCompatibility() != null && !req.getModelCompatibility().isBlank() ? req.getModelCompatibility().trim() : "Universal");
        product.setPartNumber(req.getPartNumber());
        product.setDescription(req.getDescription());
        product.setImageUrl(req.getImageUrl());
        product.setCondition(req.getCondition() != null ? req.getCondition() : ProductCondition.NEW);
        product.setWorkingStatus(req.getWorkingStatus());
        product.setDamageDetails(req.getDamageDetails());
        product.setRepairHistory(req.getRepairHistory());
        product.setPrice(req.getPrice());
        product.setQuantity(req.getQuantity() != null && req.getQuantity() >= 0 ? req.getQuantity() : 1);
        product.setSeller(seller);

        // Denormalized shop snapshot for performance
        product.setSellerName(seller.getName());
        product.setShopName(seller.getShopName() != null ? seller.getShopName() : seller.getName());
        product.setContactNumber(seller.getMobileNumber());
        product.setLocation(seller.getAddress() != null ? seller.getAddress() : (seller.getCity() != null ? seller.getCity() : "Local Workshop"));
        product.setCity(seller.getCity() != null ? seller.getCity() : "Unknown");
        product.setLatitude(seller.getLatitude());
        product.setLongitude(seller.getLongitude());
        product.setStatus(product.getQuantity() > 0 ? ProductStatus.ACTIVE : ProductStatus.SOLD_OUT);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, CreateProductRequest req) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Double oldPrice = p.getPrice();
        if (req.getTitle() != null && !req.getTitle().isBlank()) p.setTitle(req.getTitle().trim());
        if (req.getSection() != null) p.setSection(req.getSection());
        if (req.getModuleType() != null) p.setModuleType(req.getModuleType());
        if (req.getCategory() != null && !req.getCategory().isBlank()) p.setCategory(req.getCategory().trim());
        if (req.getBrand() != null && !req.getBrand().isBlank()) p.setBrand(req.getBrand().trim());
        if (req.getModelCompatibility() != null && !req.getModelCompatibility().isBlank()) p.setModelCompatibility(req.getModelCompatibility().trim());
        if (req.getPartNumber() != null) p.setPartNumber(req.getPartNumber());
        if (req.getImageUrl() != null && !req.getImageUrl().isBlank()) p.setImageUrl(req.getImageUrl());
        if (req.getPrice() != null && req.getPrice() > 0) p.setPrice(req.getPrice());
        if (req.getQuantity() != null && req.getQuantity() >= 0) {
            p.setQuantity(req.getQuantity());
            if (req.getQuantity() > 0 && p.getStatus() == ProductStatus.SOLD_OUT) {
                p.setStatus(ProductStatus.ACTIVE);
            } else if (req.getQuantity() == 0) {
                p.setStatus(ProductStatus.SOLD_OUT);
            }
        }
        if (req.getWorkingStatus() != null) p.setWorkingStatus(req.getWorkingStatus());
        if (req.getDamageDetails() != null) p.setDamageDetails(req.getDamageDetails());
        if (req.getRepairHistory() != null) p.setRepairHistory(req.getRepairHistory());
        if (req.getDescription() != null) p.setDescription(req.getDescription());
        if (req.getCondition() != null) p.setCondition(req.getCondition());
        p.setUpdatedAt(LocalDateTime.now());

        Product saved = productRepository.save(p);

        if (req.getPrice() != null && oldPrice != null && req.getPrice() < oldPrice) {
            notificationRepository.save(new Notification(
                    p.getSeller(),
                    "Price Drop Published: " + p.getTitle(),
                    "Price reduced from Rs." + oldPrice.intValue() + " to Rs." + req.getPrice().intValue(),
                    "/products/" + p.getId(),
                    NotificationType.PRICE_DROP
            ));
        }

        return saved;
    }

    public List<Product> filterProducts(ProductFilterCriteria crit) {
        List<Product> all = productRepository.findByStatus(ProductStatus.ACTIVE);

        return all.stream().filter(p -> {
            if (crit.getSection() != null && p.getSection() != crit.getSection()) return false;
            if (crit.getModuleType() != null && p.getModuleType() != crit.getModuleType()) return false;
            if (crit.getCondition() != null && p.getCondition() != crit.getCondition()) return false;

            if (crit.getCategory() != null && !crit.getCategory().isBlank()
                    && !crit.getCategory().equalsIgnoreCase("all")
                    && !p.getCategory().equalsIgnoreCase(crit.getCategory())) {
                return false;
            }

            if (crit.getBrand() != null && !crit.getBrand().isBlank()
                    && !crit.getBrand().equalsIgnoreCase("all")
                    && !p.getBrand().equalsIgnoreCase(crit.getBrand())) {
                return false;
            }

            if (crit.getModel() != null && !crit.getModel().isBlank()) {
                String m = crit.getModel().toLowerCase();
                boolean modelMatch = (p.getModelCompatibility() != null && p.getModelCompatibility().toLowerCase().contains(m))
                        || (p.getTitle() != null && p.getTitle().toLowerCase().contains(m));
                if (!modelMatch) return false;
            }

            if (crit.getMinPrice() != null && p.getPrice() < crit.getMinPrice()) return false;
            if (crit.getMaxPrice() != null && p.getPrice() > crit.getMaxPrice()) return false;

            if (crit.getCity() != null && !crit.getCity().isBlank() && !crit.getCity().equalsIgnoreCase("all")) {
                if (p.getCity() == null || !p.getCity().equalsIgnoreCase(crit.getCity())) {
                    return false;
                }
            }

            if (crit.getSearch() != null && !crit.getSearch().isBlank()) {
                String q = crit.getSearch().toLowerCase();
                boolean match = (p.getTitle() != null && p.getTitle().toLowerCase().contains(q))
                        || (p.getBrand() != null && p.getBrand().toLowerCase().contains(q))
                        || (p.getCategory() != null && p.getCategory().toLowerCase().contains(q))
                        || (p.getModelCompatibility() != null && p.getModelCompatibility().toLowerCase().contains(q))
                        || (p.getPartNumber() != null && p.getPartNumber().toLowerCase().contains(q))
                        || (p.getDescription() != null && p.getDescription().toLowerCase().contains(q));
                if (!match) return false;
            }

            // Distance calculation if user coords and max distance provided
            if (crit.getUserLat() != null && crit.getUserLng() != null && crit.getMaxDistanceKm() != null) {
                if (p.getLatitude() != null && p.getLongitude() != null) {
                    double dist = calculateDistance(crit.getUserLat(), crit.getUserLng(), p.getLatitude(), p.getLongitude());
                    if (dist > crit.getMaxDistanceKm()) return false;
                } else if (crit.getCity() != null && !crit.getCity().isBlank()) {
                    if (p.getCity() == null || !p.getCity().equalsIgnoreCase(crit.getCity())) return false;
                } else {
                    return false;
                }
            }

            return true;
        }).collect(Collectors.toList());
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional
    public void incrementViews(Long id) {
        productRepository.findById(id).ifPresent(p -> {
            p.setViewsCount(p.getViewsCount() + 1);
            productRepository.save(p);
        });
    }

    public List<Product> getProductsBySeller(Long sellerId) {
        return productRepository.findBySellerId(sellerId);
    }

    @Transactional
    public Product updateStatus(Long id, ProductStatus status) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        p.setStatus(status);
        return productRepository.save(p);
    }

    // Haversine formula to compute distance in km
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
