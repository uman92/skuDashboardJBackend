package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.ValidatedSKU;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ValidatedSKURepository extends JpaRepository<ValidatedSKU, String> {
    
    // Find by SKU ID
    ValidatedSKU findBySkuId(String skuId);
    
    // Find by validation method
    List<ValidatedSKU> findByValidationMethod(String validationMethod);
    
    // Find by category
    List<ValidatedSKU> findByCategory(String category);
    
    // Find by brand
    List<ValidatedSKU> findByBrand(String brand);
    
    // Find by validation timestamp range
    List<ValidatedSKU> findByValidationTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    // Find by price range
    List<ValidatedSKU> findByPriceBetween(Double minPrice, Double maxPrice);
    
    // Find by warehouse
    List<ValidatedSKU> findByWarehouse(String warehouse);
    
    // Find by transactable status
    List<ValidatedSKU> findByTransactable(Boolean transactable);
    
    // Custom query to find SKUs validated in the last N days
    @Query("SELECT v FROM ValidatedSKU v WHERE v.validationTimestamp >= :daysAgo")
    List<ValidatedSKU> findRecentlyValidated(@Param("daysAgo") LocalDateTime daysAgo);
    
    // Count by validation method
    long countByValidationMethod(String validationMethod);
    
    // Count by category
    long countByCategory(String category);
    
    // Check if SKU exists
    boolean existsBySkuId(String skuId);
}

