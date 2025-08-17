package com.example.demo.controller;

import com.example.demo.entity.ValidatedSKU;
import com.example.demo.entity.FailedSKU;
import com.example.demo.service.SKUStorageService;
import com.example.demo.service.SKUStorageService.ValidationStatistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sku-data")
@CrossOrigin(origins = "*")
public class SKUDataController {

    @Autowired
    private SKUStorageService skuStorageService;

    /**
     * Get all successfully validated SKUs
     */
    @GetMapping("/validated")
    public ResponseEntity<List<ValidatedSKU>> getAllValidatedSKUs() {
        try {
            List<ValidatedSKU> validatedSKUs = skuStorageService.getAllValidatedSKUs();
            return ResponseEntity.ok(validatedSKUs);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get all failed SKUs
     */
    @GetMapping("/failed")
    public ResponseEntity<List<FailedSKU>> getAllFailedSKUs() {
        try {
            List<FailedSKU> failedSKUs = skuStorageService.getAllFailedSKUs();
            return ResponseEntity.ok(failedSKUs);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get a specific validated SKU by SKU ID
     */
    @GetMapping("/validated/{skuId}")
    public ResponseEntity<ValidatedSKU> getValidatedSKUBySkuId(@PathVariable String skuId) {
        try {
            ValidatedSKU validatedSKU = skuStorageService.getValidatedSKUBySkuId(skuId);
            if (validatedSKU != null) {
                return ResponseEntity.ok(validatedSKU);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get a specific failed SKU by SKU ID
     */
    @GetMapping("/failed/{skuId}")
    public ResponseEntity<FailedSKU> getFailedSKUBySkuId(@PathVariable String skuId) {
        try {
            FailedSKU failedSKU = skuStorageService.getFailedSKUBySkuId(skuId);
            if (failedSKU != null) {
                return ResponseEntity.ok(failedSKU);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get validation statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ValidationStatistics> getValidationStatistics() {
        try {
            ValidationStatistics stats = skuStorageService.getValidationStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Check if a SKU exists in the database
     */
    @GetMapping("/exists/{skuId}")
    public ResponseEntity<Boolean> checkSkuExists(@PathVariable String skuId) {
        try {
            boolean exists = skuStorageService.skuExists(skuId);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get validated SKUs by category
     */
    @GetMapping("/validated/category/{category}")
    public ResponseEntity<List<ValidatedSKU>> getValidatedSKUsByCategory(@PathVariable String category) {
        try {
            // This would need to be implemented in the repository
            // For now, we'll filter from all validated SKUs
            List<ValidatedSKU> allValidated = skuStorageService.getAllValidatedSKUs();
            List<ValidatedSKU> filtered = allValidated.stream()
                .filter(sku -> category.equalsIgnoreCase(sku.getCategory()))
                .collect(Collectors.toList());
            return ResponseEntity.ok(filtered);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get failed SKUs by category
     */
    @GetMapping("/failed/category/{category}")
    public ResponseEntity<List<FailedSKU>> getFailedSKUsByCategory(@PathVariable String category) {
        try {
            // This would need to be implemented in the repository
            // For now, we'll filter from all failed SKUs
            List<FailedSKU> allFailed = skuStorageService.getAllFailedSKUs();
            List<FailedSKU> filtered = allFailed.stream()
                .filter(sku -> category.equalsIgnoreCase(sku.getCategory()))
                .collect(Collectors.toList());
            return ResponseEntity.ok(filtered);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get validated SKUs by validation method
     */
    @GetMapping("/validated/method/{method}")
    public ResponseEntity<List<ValidatedSKU>> getValidatedSKUsByMethod(@PathVariable String method) {
        try {
            // This would need to be implemented in the repository
            // For now, we'll filter from all validated SKUs
            List<ValidatedSKU> allValidated = skuStorageService.getAllValidatedSKUs();
            List<ValidatedSKU> filtered = allValidated.stream()
                .filter(sku -> method.equalsIgnoreCase(sku.getValidationMethod()))
                .collect(Collectors.toList());
            return ResponseEntity.ok(filtered);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get failed SKUs by validation method
     */
    @GetMapping("/failed/method/{method}")
    public ResponseEntity<List<FailedSKU>> getFailedSKUsByMethod(@PathVariable String method) {
        try {
            // This would need to be implemented in the repository
            // For now, we'll filter from all failed SKUs
            List<FailedSKU> allFailed = skuStorageService.getAllFailedSKUs();
            List<FailedSKU> filtered = allFailed.stream()
                .filter(sku -> method.equalsIgnoreCase(sku.getValidationMethod()))
                .collect(Collectors.toList());
            return ResponseEntity.ok(filtered);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
