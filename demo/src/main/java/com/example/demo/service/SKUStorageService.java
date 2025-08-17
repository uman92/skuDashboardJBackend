package com.example.demo.service;

import com.example.demo.dto.SKU;
import com.example.demo.entity.ValidatedSKU;
import com.example.demo.entity.FailedSKU;
import com.example.demo.repository.ValidatedSKURepository;
import com.example.demo.repository.FailedSKURepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class SKUStorageService {

    private static final Logger logger = LoggerFactory.getLogger(SKUStorageService.class);

    @Autowired
    private ValidatedSKURepository validatedSKURepository;

    @Autowired
    private FailedSKURepository failedSKURepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Store a successfully validated SKU
     */
    public void storeValidatedSKU(SKU sku, String validationMethod) {
        try {
            ValidatedSKU validatedSKU = new ValidatedSKU();
            validatedSKU.setId(UUID.randomUUID().toString());
            validatedSKU.setSkuId(sku.getSkuId());
            validatedSKU.setValidationMethod(validationMethod);

            // Set product enrichment data
            if (sku.getProductEnrichment() != null) {
                validatedSKU.setFacetId(sku.getProductEnrichment().getFacet_id());
                validatedSKU.setCategory(sku.getProductEnrichment().getCategory());
                validatedSKU.setBrand(sku.getProductEnrichment().getBrand());
                validatedSKU.setTransactable(sku.getProductEnrichment().getFacetSection() != null ? 
                    sku.getProductEnrichment().getFacetSection().getTransactable() : null);
                
                // Store attributes as JSON string
                if (sku.getProductEnrichment().getAttributes() != null) {
                    validatedSKU.setAttributes(objectMapper.writeValueAsString(sku.getProductEnrichment().getAttributes()));
                }
            }

            // Set SKU full info
            if (sku.getSku_full_info() != null) {
                validatedSKU.setProductName(sku.getSku_full_info().getName());
                validatedSKU.setDescription(sku.getSku_full_info().getDescription());
                validatedSKU.setPrice(sku.getSku_full_info().getPrice());
                validatedSKU.setCurrency(sku.getSku_full_info().getCurrency());
                validatedSKU.setAvailability(sku.getSku_full_info().getAvailability());
                validatedSKU.setWeight(sku.getSku_full_info().getWeight());
                
                if (sku.getSku_full_info().getDimensions() != null) {
                    validatedSKU.setLength(sku.getSku_full_info().getDimensions().getLength());
                    validatedSKU.setWidth(sku.getSku_full_info().getDimensions().getWidth());
                    validatedSKU.setHeight(sku.getSku_full_info().getDimensions().getHeight());
                    validatedSKU.setUnit(sku.getSku_full_info().getDimensions().getUnit());
                }
                
                // Store images as JSON string
                if (sku.getSku_full_info().getImages() != null) {
                    validatedSKU.setImages(objectMapper.writeValueAsString(sku.getSku_full_info().getImages()));
                }
            }

            // Set OLIF data
            if (sku.getOlifData() != null) {
                validatedSKU.setOrigin(sku.getOlifData().getOrigin());
                validatedSKU.setImportDate(sku.getOlifData().getImportDate());
                
                // Store compliance certifications as JSON string
                if (sku.getOlifData().getComplianceCertifications() != null) {
                    validatedSKU.setComplianceCertifications(objectMapper.writeValueAsString(sku.getOlifData().getComplianceCertifications()));
                }
            }

            // Set other fields
            validatedSKU.setGtin(sku.getGtin());
            validatedSKU.setMtepSubstitutionsAllowed(sku.getMtep_substitutions_allowed());
            validatedSKU.setWarehouse(sku.getWarehouse());

            // Set audit info
            if (sku.getAuditInfo() != null) {
                validatedSKU.setCreatedBy(sku.getAuditInfo().getCreatedBy());
                validatedSKU.setCreatedAt(sku.getAuditInfo().getCreatedAt());
                validatedSKU.setLastModifiedBy(sku.getAuditInfo().getLastModifiedBy());
                validatedSKU.setLastModifiedAt(sku.getAuditInfo().getLastModifiedAt());
            }

            validatedSKURepository.save(validatedSKU);
            logger.info("Stored validated SKU: {} with method: {}", sku.getSkuId(), validationMethod);

        } catch (JsonProcessingException e) {
            logger.error("Error storing validated SKU {}: {}", sku.getSkuId(), e.getMessage());
        } catch (Exception e) {
            logger.error("Error storing validated SKU {}: {}", sku.getSkuId(), e.getMessage());
        }
    }

    /**
     * Store a failed SKU with failure reasons
     */
    public void storeFailedSKU(SKU sku, String validationMethod, List<String> failureReasons) {
        try {
            // Filter out technical messages and keep only business validation errors
            List<String> businessErrors = filterBusinessValidationErrors(failureReasons);
            
            FailedSKU failedSKU = new FailedSKU();
            failedSKU.setId(UUID.randomUUID().toString());
            failedSKU.setSkuId(sku.getSkuId());
            failedSKU.setValidationMethod(validationMethod);
            failedSKU.setFailureReasons(objectMapper.writeValueAsString(businessErrors));

            // Set product enrichment data
            if (sku.getProductEnrichment() != null) {
                failedSKU.setFacetId(sku.getProductEnrichment().getFacet_id());
                failedSKU.setCategory(sku.getProductEnrichment().getCategory());
                failedSKU.setBrand(sku.getProductEnrichment().getBrand());
                failedSKU.setTransactable(sku.getProductEnrichment().getFacetSection() != null ? 
                    sku.getProductEnrichment().getFacetSection().getTransactable() : null);
                
                // Store attributes as JSON string
                if (sku.getProductEnrichment().getAttributes() != null) {
                    failedSKU.setAttributes(objectMapper.writeValueAsString(sku.getProductEnrichment().getAttributes()));
                }
            }

            // Set SKU full info
            if (sku.getSku_full_info() != null) {
                failedSKU.setProductName(sku.getSku_full_info().getName());
                failedSKU.setDescription(sku.getSku_full_info().getDescription());
                failedSKU.setPrice(sku.getSku_full_info().getPrice());
                failedSKU.setCurrency(sku.getSku_full_info().getCurrency());
                failedSKU.setAvailability(sku.getSku_full_info().getAvailability());
                failedSKU.setWeight(sku.getSku_full_info().getWeight());
                
                if (sku.getSku_full_info().getDimensions() != null) {
                    failedSKU.setLength(sku.getSku_full_info().getDimensions().getLength());
                    failedSKU.setWidth(sku.getSku_full_info().getDimensions().getWidth());
                    failedSKU.setHeight(sku.getSku_full_info().getDimensions().getHeight());
                    failedSKU.setUnit(sku.getSku_full_info().getDimensions().getUnit());
                }
                
                // Store images as JSON string
                if (sku.getSku_full_info().getImages() != null) {
                    failedSKU.setImages(objectMapper.writeValueAsString(sku.getSku_full_info().getImages()));
                }
            }

            // Set OLIF data
            if (sku.getOlifData() != null) {
                failedSKU.setOrigin(sku.getOlifData().getOrigin());
                failedSKU.setImportDate(sku.getOlifData().getImportDate());
                
                // Store compliance certifications as JSON string
                if (sku.getOlifData().getComplianceCertifications() != null) {
                    failedSKU.setComplianceCertifications(objectMapper.writeValueAsString(sku.getOlifData().getComplianceCertifications()));
                }
            }

            // Set other fields
            failedSKU.setGtin(sku.getGtin());
            failedSKU.setMtepSubstitutionsAllowed(sku.getMtep_substitutions_allowed());
            failedSKU.setWarehouse(sku.getWarehouse());

            // Set audit info
            if (sku.getAuditInfo() != null) {
                failedSKU.setCreatedBy(sku.getAuditInfo().getCreatedBy());
                failedSKU.setCreatedAt(sku.getAuditInfo().getCreatedAt());
                failedSKU.setLastModifiedBy(sku.getAuditInfo().getLastModifiedBy());
                failedSKU.setLastModifiedAt(sku.getAuditInfo().getLastModifiedAt());
            }

            failedSKURepository.save(failedSKU);
            logger.info("Stored failed SKU: {} with method: {} and {} business validation errors (filtered from {} total reasons)", 
                       sku.getSkuId(), validationMethod, businessErrors.size(), failureReasons.size());
            
            // Log what was filtered out for debugging
            if (businessErrors.size() != failureReasons.size()) {
                List<String> filteredOut = failureReasons.stream()
                    .filter(reason -> isTechnicalMessage(reason))
                    .collect(Collectors.toList());
                logger.debug("Filtered out technical messages for SKU {}: {}", sku.getSkuId(), filteredOut);
            }

        } catch (JsonProcessingException e) {
            logger.error("Error storing failed SKU {}: {}", sku.getSkuId(), e.getMessage());
        } catch (Exception e) {
            logger.error("Error storing failed SKU {}: {}", sku.getSkuId(), e.getMessage());
        }
    }

    /**
     * Get all validated SKUs
     */
    public List<ValidatedSKU> getAllValidatedSKUs() {
        return validatedSKURepository.findAll();
    }

    /**
     * Get all failed SKUs
     */
    public List<FailedSKU> getAllFailedSKUs() {
        return failedSKURepository.findAll();
    }

    /**
     * Get validated SKU by SKU ID
     */
    public ValidatedSKU getValidatedSKUBySkuId(String skuId) {
        return validatedSKURepository.findBySkuId(skuId);
    }

    /**
     * Get failed SKU by SKU ID
     */
    public FailedSKU getFailedSKUBySkuId(String skuId) {
        return failedSKURepository.findBySkuId(skuId);
    }

    /**
     * Get validation statistics
     */
    public ValidationStatistics getValidationStatistics() {
        long totalValidated = validatedSKURepository.count();
        long totalFailed = failedSKURepository.count();
        long geminiValidated = validatedSKURepository.countByValidationMethod("GEMINI");
        long localValidated = validatedSKURepository.countByValidationMethod("LOCAL_FALLBACK");
        long geminiFailed = failedSKURepository.countByValidationMethod("GEMINI");
        long localFailed = failedSKURepository.countByValidationMethod("LOCAL_FALLBACK");

        return new ValidationStatistics(totalValidated, totalFailed, geminiValidated, localValidated, geminiFailed, localFailed);
    }

    /**
     * Filter out technical messages and keep only business validation errors
     */
    private List<String> filterBusinessValidationErrors(List<String> failureReasons) {
        if (failureReasons == null || failureReasons.isEmpty()) {
            return new ArrayList<>();
        }

        return failureReasons.stream()
            .filter(reason -> !isTechnicalMessage(reason))
            .collect(Collectors.toList());
    }

    /**
     * Check if a failure reason is a technical message that should not be stored
     */
    private boolean isTechnicalMessage(String reason) {
        if (reason == null) {
            return true;
        }

        String lowerReason = reason.toLowerCase();
        
        // Filter out Gemini API failure messages
        if (lowerReason.contains("gemini api is currently overloaded") ||
            lowerReason.contains("gemini api authentication failed") ||
            lowerReason.contains("gemini api rate limit exceeded") ||
            lowerReason.contains("gemini api error")) {
            return true;
        }
        
        // Filter out fallback indicators
        if (lowerReason.contains("using local validation as fallback") ||
            lowerReason.contains("local validation also failed")) {
            return true;
        }
        
        // Filter out generic error messages
        if (lowerReason.contains("please try again later") ||
            lowerReason.contains("please check your api key")) {
            return true;
        }
        
        return false;
    }

    /**
     * Check if SKU exists in either table
     */
    public boolean skuExists(String skuId) {
        return validatedSKURepository.existsBySkuId(skuId) || failedSKURepository.existsBySkuId(skuId);
    }

    /**
     * Inner class for validation statistics
     */
    public static class ValidationStatistics {
        private final long totalValidated;
        private final long totalFailed;
        private final long geminiValidated;
        private final long localValidated;
        private final long geminiFailed;
        private final long localFailed;

        public ValidationStatistics(long totalValidated, long totalFailed, long geminiValidated, 
                                 long localValidated, long geminiFailed, long localFailed) {
            this.totalValidated = totalValidated;
            this.totalFailed = totalFailed;
            this.geminiValidated = geminiValidated;
            this.localValidated = localValidated;
            this.geminiFailed = geminiFailed;
            this.localFailed = localFailed;
        }

        // Getters
        public long getTotalValidated() { return totalValidated; }
        public long getTotalFailed() { return totalFailed; }
        public long getGeminiValidated() { return geminiValidated; }
        public long getLocalValidated() { return localValidated; }
        public long getGeminiFailed() { return geminiFailed; }
        public long getLocalFailed() { return localFailed; }
        public long getTotalProcessed() { return totalValidated + totalFailed; }
    }
}
