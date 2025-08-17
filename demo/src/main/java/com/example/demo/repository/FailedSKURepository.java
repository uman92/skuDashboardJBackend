package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.FailedSKU;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FailedSKURepository extends JpaRepository<FailedSKU, String> {
    
    // Find by SKU ID
    FailedSKU findBySkuId(String skuId);
    
    // Find by validation method
    List<FailedSKU> findByValidationMethod(String validationMethod);
    
    // Find by category
    List<FailedSKU> findByCategory(String category);
    
    // Find by brand
    List<FailedSKU> findByBrand(String brand);
    
    // Find by validation timestamp range
    List<FailedSKU> findByValidationTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    // Find by failure reasons containing specific text
    @Query("SELECT f FROM FailedSKU f WHERE f.failureReasons LIKE %:failureReason%")
    List<FailedSKU> findByFailureReasonContaining(@Param("failureReason") String failureReason);
    
    // Find by warehouse
    List<FailedSKU> findByWarehouse(String warehouse);
    
    // Find by transactable status
    List<FailedSKU> findByTransactable(Boolean transactable);
    
    // Custom query to find SKUs that failed in the last N days
    @Query("SELECT f FROM FailedSKU f WHERE f.validationTimestamp >= :daysAgo")
    List<FailedSKU> findRecentlyFailed(@Param("daysAgo") LocalDateTime daysAgo);
    
    // Count by validation method
    long countByValidationMethod(String validationMethod);
    
    // Count by category
    long countByCategory(String category);
    
    // Check if SKU exists
    boolean existsBySkuId(String skuId);
    
    // Find SKUs with multiple failure reasons
    @Query("SELECT f FROM FailedSKU f WHERE LENGTH(f.failureReasons) > 50")
    List<FailedSKU> findWithMultipleFailures();
}

