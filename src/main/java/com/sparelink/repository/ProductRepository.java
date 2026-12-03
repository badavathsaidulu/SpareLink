package com.sparelink.repository;

import com.sparelink.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    List<Product> findByStatus(ProductStatus status);

    List<Product> findBySellerId(Long sellerId);

    List<Product> findBySectionAndStatus(SectionType section, ProductStatus status);

    List<Product> findBySectionAndModuleTypeAndStatus(SectionType section, ModuleType moduleType, ProductStatus status);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND (" +
            "LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.brand) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.modelCompatibility) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.partNumber) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Product> searchProducts(@Param("query") String query);

    long countByStatus(ProductStatus status);
}
