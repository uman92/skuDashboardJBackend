package com.example.demo.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.demo.dto.SKU;
import com.example.demo.dto.ValidationResponse;
import com.example.demo.service.SKUStorageService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class SKUService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private static final Logger logger = LoggerFactory.getLogger(SKUService.class);

    @Autowired
    private SKUStorageService skuStorageService;

    // Gemini API configuration
    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent}")
    private String geminiApiUrl;

    @Autowired
    public SKUService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public ValidationResponse validateSkus(List<SKU> skus) {
        logger.info("Starting validation for {} SKU records using Gemini API", skus == null ? 0 : skus.size());
        
        if (skus == null || skus.isEmpty()) {
            return new ValidationResponse(new ArrayList<>(), 0, 0, 0);
        }

        List<ValidationResponse.SKUValidationResult> validationResults = new ArrayList<>();
        boolean geminiApiAvailable = true;
        boolean localValidationUsed = false;
        
        for (SKU sku : skus) {
            ValidationResponse.SKUValidationResult result = validateSingleSku(sku);
            validationResults.add(result);
            
            // Check if Gemini API is having issues or local validation was used
            if (result.getFailedChecks().stream().anyMatch(check -> 
                check.contains("overloaded") || check.contains("authentication failed") || 
                check.contains("rate limit") || check.contains("Gemini API error"))) {
                geminiApiAvailable = false;
            }
            
            // Check if local validation was used as fallback
            if (result.getFailedChecks().stream().anyMatch(check -> 
                check.contains("Using local validation as fallback"))) {
                localValidationUsed = true;
            }
        }

        int totalCount = validationResults.size();
        int validCount = (int) validationResults.stream().filter(ValidationResponse.SKUValidationResult::isValid).count();
        int invalidCount = totalCount - validCount;

        if (!geminiApiAvailable) {
            if (localValidationUsed) {
                logger.warn("Gemini API validation failed, but local validation fallback was successful. Total: {}, Valid: {}, Invalid: {}", 
                           totalCount, validCount, invalidCount);
            } else {
                logger.error("Gemini API validation failed and local validation also failed. Total: {}, Valid: {}, Invalid: {}", 
                           totalCount, validCount, invalidCount);
            }
        } else {
            logger.info("Validation completed successfully using Gemini API. Total: {}, Valid: {}, Invalid: {}", 
                       totalCount, validCount, invalidCount);
        }
        
        return new ValidationResponse(validationResults, totalCount, validCount, invalidCount);
    }

    private ValidationResponse.SKUValidationResult validateSingleSku(SKU sku) {
        logger.debug("Validating SKU: {}", sku.getSkuId());
        
        try {
            // Try Gemini API first
            String prompt = buildValidationPrompt(sku);
            String geminiResponse = callGeminiAPI(prompt);
            List<String> failedChecks = parseGeminiResponse(geminiResponse);
            
            boolean isValid = failedChecks.isEmpty();
            
            // Store validation result in database
            if (isValid) {
                skuStorageService.storeValidatedSKU(sku, "GEMINI");
            } else {
                skuStorageService.storeFailedSKU(sku, "GEMINI", failedChecks);
            }
            
            logger.debug("SKU {} validation result (Gemini): valid={}, failedChecks={}", 
                        sku.getSkuId(), isValid, failedChecks);
            
            return new ValidationResponse.SKUValidationResult(sku.getSkuId(), isValid, failedChecks);
            
        } catch (Exception e) {
            logger.warn("Gemini API failed for SKU {}: {}. Falling back to local validation.", 
                       sku.getSkuId(), e.getMessage());
            
            // Fallback to local validation
            try {
                List<String> failedChecks = validateSkuLocally(sku);
                boolean isValid = failedChecks.isEmpty();
                
                // Add information about Gemini API failure and fallback to local validation
                List<String> enhancedFailedChecks = new ArrayList<>();
                
                // Add Gemini API failure reason
                if (e.getMessage().contains("503") || e.getMessage().contains("overloaded")) {
                    enhancedFailedChecks.add("Gemini API is currently overloaded. Please try again later.");
                } else if (e.getMessage().contains("401") || e.getMessage().contains("403")) {
                    enhancedFailedChecks.add("Gemini API authentication failed. Please check your API key.");
                } else if (e.getMessage().contains("429")) {
                    enhancedFailedChecks.add("Gemini API rate limit exceeded. Please try again later.");
                } else {
                    enhancedFailedChecks.add("Gemini API error: " + e.getMessage());
                }
                
                // Add indication that local validation was used
                enhancedFailedChecks.add("Using local validation as fallback due to Gemini API failure.");
                
                // Add actual validation results from local validation
                if (!failedChecks.isEmpty()) {
                    enhancedFailedChecks.addAll(failedChecks);
                }
                
                // Store validation result in database
                if (isValid) {
                    skuStorageService.storeValidatedSKU(sku, "LOCAL_FALLBACK");
                } else {
                    skuStorageService.storeFailedSKU(sku, "LOCAL_FALLBACK", enhancedFailedChecks);
                }
                
                logger.debug("SKU {} validation result (Local fallback): valid={}, failedChecks={}", 
                            sku.getSkuId(), isValid, enhancedFailedChecks);
                
                return new ValidationResponse.SKUValidationResult(sku.getSkuId(), isValid, enhancedFailedChecks);
                
            } catch (Exception localEx) {
                logger.error("Both Gemini API and local validation failed for SKU {}: {}", 
                           sku.getSkuId(), localEx.getMessage());
                
                // Return error result with Gemini API failure reason
                List<String> failedChecks = new ArrayList<>();
                
                // Add Gemini API failure reason
                if (e.getMessage().contains("503") || e.getMessage().contains("overloaded")) {
                    failedChecks.add("Gemini API is currently overloaded. Please try again later.");
                } else if (e.getMessage().contains("401") || e.getMessage().contains("403")) {
                    failedChecks.add("Gemini API authentication failed. Please check your API key.");
                } else if (e.getMessage().contains("429")) {
                    failedChecks.add("Gemini API rate limit exceeded. Please try again later.");
                } else {
                    failedChecks.add("Gemini API error: " + e.getMessage());
                }
                
                failedChecks.add("Local validation also failed: " + localEx.getMessage());
                
                // Store failed SKU in database
                skuStorageService.storeFailedSKU(sku, "LOCAL_FALLBACK", failedChecks);
                
                return new ValidationResponse.SKUValidationResult(sku.getSkuId(), false, failedChecks);
            }
        }
    }

    private String buildValidationPrompt(SKU sku) throws Exception {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a SKU validation expert. Analyze the following SKU data and check if it meets all required criteria.\n\n");
        prompt.append("VALIDATION RULES:\n");
        prompt.append("1. The SKU must have a 'facet_id' attribute in productEnrichment\n");
        prompt.append("2. The SKU must have 'sku_full_info' present\n");
        prompt.append("3. The SKU must have 'olifData' present\n");
        prompt.append("4. The SKU must have a defined and non-empty 'gtin'\n");
        prompt.append("5. The SKU must have 'mtep_substitutions_allowed' field populated\n");
        prompt.append("6. The SKU must be 'transactable' in the facet section\n\n");
        
        prompt.append("SKU DATA:\n");
        prompt.append(objectMapper.writeValueAsString(sku));
        prompt.append("\n\n");
        
        prompt.append("INSTRUCTIONS:\n");
        prompt.append("- Analyze the SKU against all 6 validation rules\n");
        prompt.append("- Return ONLY a JSON array of failed validation checks\n");
        prompt.append("- If all validations pass, return an empty array: []\n");
        prompt.append("- Return specific error messages for each failed rule\n");
        prompt.append("- Example response format: [\"Missing facet_id\", \"Empty gtin\"]\n");
        prompt.append("- No prose, no markdown, just the JSON array\n");
        
        return prompt.toString();
    }

    private String callGeminiAPI(String prompt) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> content = new HashMap<>();
        List<Map<String, Object>> parts = new ArrayList<>();
        parts.add(part);
        content.put("parts", parts);

        List<Map<String, Object>> contents = new ArrayList<>();
        contents.add(content);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", contents);

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
        String urlWithKey = geminiApiUrl + "?key=" + geminiApiKey;
        
        logger.debug("Calling Gemini API for SKU validation");
        ResponseEntity<String> response = restTemplate.exchange(urlWithKey, HttpMethod.POST, entity, String.class);
        
        if (response.getStatusCode().is2xxSuccessful()) {
            logger.debug("Gemini API call successful");
            return response.getBody();
        } else {
            throw new RuntimeException("Gemini API call failed with status: " + response.getStatusCode());
        }
    }

    private List<String> parseGeminiResponse(String geminiResponse) throws Exception {
        try {
        // Parse Gemini response: candidates[0].content.parts[0].text contains the JSON array
            JsonNode root = objectMapper.readTree(geminiResponse);
        JsonNode candidates = root.path("candidates");
            
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode first = candidates.get(0);
            JsonNode partsNode = first.path("content").path("parts");
                
            if (partsNode.isArray() && partsNode.size() > 0) {
                JsonNode textNode = partsNode.get(0).path("text");
                if (textNode != null && !textNode.isMissingNode()) {
                    String contentText = textNode.asText();
                        return extractFailedChecksFromText(contentText);
                    }
                }
            }
            
            logger.warn("Could not parse Gemini response structure, falling back to local validation");
            return new ArrayList<>();
            
        } catch (Exception e) {
            logger.error("Error parsing Gemini response: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<String> extractFailedChecksFromText(String text) throws Exception {
        if (text == null || text.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String trimmed = text.trim();
        
        // Try to extract JSON array from the response
        int start = trimmed.indexOf('[');
        int end = trimmed.lastIndexOf(']');
        
        if (start >= 0 && end >= start) {
            String arrayOnly = trimmed.substring(start, end + 1);
            try {
                List<String> failedChecks = objectMapper.readValue(arrayOnly, new TypeReference<List<String>>() {});
                return failedChecks != null ? failedChecks : new ArrayList<>();
            } catch (Exception e) {
                logger.warn("Could not parse JSON array from Gemini response: {}", e.getMessage());
                return new ArrayList<>();
            }
        }
        
        // If no JSON array found, try to extract error messages from text
        List<String> failedChecks = new ArrayList<>();
        if (trimmed.toLowerCase().contains("missing") || trimmed.toLowerCase().contains("empty") || 
            trimmed.toLowerCase().contains("failed") || trimmed.toLowerCase().contains("invalid")) {
            failedChecks.add("Validation failed - check Gemini response");
        }
        
        return failedChecks;
    }

    // Fallback local validation method for when Gemini API is unavailable
    public List<String> validateSkuLocally(SKU sku) {
        List<String> failedChecks = new ArrayList<>();
        
        // Rule 1: Check if facet_id is present
        if (sku.getProductEnrichment() == null || 
            sku.getProductEnrichment().getFacet_id() == null || 
            sku.getProductEnrichment().getFacet_id().trim().isEmpty()) {
            failedChecks.add("Missing facet_id");
        }
        
        // Rule 2: Check if sku_full_info is present
        if (sku.getSku_full_info() == null) {
            failedChecks.add("Missing sku_full_info");
        }
        
        // Rule 3: Check if olifData is present
        if (sku.getOlifData() == null) {
            failedChecks.add("Missing olifData");
        }
        
        // Rule 4: Check if gtin is defined and non-empty
        if (sku.getGtin() == null || sku.getGtin().trim().isEmpty()) {
            failedChecks.add("Empty gtin");
        }
        
        // Rule 5: Check if mtep_substitutions_allowed is populated
        if (sku.getMtep_substitutions_allowed() == null) {
            failedChecks.add("Missing mtep_substitutions_allowed");
        }
        
        // Rule 6: Check if SKU is transactable
        if (sku.getProductEnrichment() == null || 
            sku.getProductEnrichment().getFacetSection() == null || 
            sku.getProductEnrichment().getFacetSection().getTransactable() == null ||
            !sku.getProductEnrichment().getFacetSection().getTransactable()) {
            failedChecks.add("SKU not transactable");
        }
        
        return failedChecks;
    }
}


