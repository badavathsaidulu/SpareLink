package com.sparelink.controller;

import com.sparelink.dto.CreateProductRequest;
import com.sparelink.dto.ProductFilterCriteria;
import com.sparelink.model.ModuleType;
import com.sparelink.model.Product;
import com.sparelink.model.ProductCondition;
import com.sparelink.model.ProductStatus;
import com.sparelink.model.SectionType;
import com.sparelink.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getProducts(
            @RequestParam(required = false) SectionType section,
            @RequestParam(required = false) ModuleType moduleType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) ProductCondition condition,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double userLat,
            @RequestParam(required = false) Double userLng,
            @RequestParam(required = false) Double maxDistanceKm) {

        ProductFilterCriteria crit = new ProductFilterCriteria();
        crit.setSection(section);
        crit.setModuleType(moduleType);
        crit.setCategory(category);
        crit.setBrand(brand);
        crit.setModel(model);
        crit.setCondition(condition);
        crit.setMinPrice(minPrice);
        crit.setMaxPrice(maxPrice);
        crit.setSearch(search);
        crit.setCity(city);
        crit.setUserLat(userLat);
        crit.setUserLng(userLng);
        crit.setMaxDistanceKm(maxDistanceKm);

        return ResponseEntity.ok(productService.filterProducts(crit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        productService.incrementViews(id);
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody CreateProductRequest req) {
        try {
            Product created = productService.createProduct(req);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Product>> getSellerListings(@PathVariable Long sellerId) {
        return ResponseEntity.ok(productService.getProductsBySeller(sellerId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody CreateProductRequest req) {
        try {
            return ResponseEntity.ok(productService.updateProduct(id, req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateProductStatus(
            @PathVariable Long id,
            @RequestParam ProductStatus status) {
        try {
            return ResponseEntity.ok(productService.updateStatus(id, status));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
