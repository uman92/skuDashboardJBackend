package com.example.demo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.demo.dto.SKU;
import com.example.demo.dto.ValidationResponse;
import com.example.demo.service.SKUService;

@SpringBootTest
class DemoApplicationTests {

    @Autowired
    private SKUService skuService;

    @Test
    void contextLoads() {
        // Basic context loading test
    }

    @Test
    void testValidSkuValidation() {
        // Create a valid SKU
        SKU validSku = createValidSku();
        
        List<SKU> skus = Arrays.asList(validSku);
        ValidationResponse response = skuService.validateSkus(skus);
        
        assertNotNull(response);
        assertEquals(1, response.getTotalCount());
        assertEquals(1, response.getResults().size());
        
        ValidationResponse.SKUValidationResult result = response.getResults().get(0);
        assertEquals("SKU0001", result.getSkuId());
        // Note: Validation result depends on Gemini API availability
        // If Gemini fails, it will fall back to local validation
        assertNotNull(result.getFailedChecks());
    }

    @Test
    void testInvalidSkuValidation() {
        // Create an invalid SKU (missing facet_id, empty gtin)
        SKU invalidSku = createInvalidSku();
        
        List<SKU> skus = Arrays.asList(invalidSku);
        ValidationResponse response = skuService.validateSkus(skus);
        
        assertNotNull(response);
        assertEquals(1, response.getTotalCount());
        assertEquals(1, response.getResults().size());
        
        ValidationResponse.SKUValidationResult result = response.getResults().get(0);
        assertEquals("SKU0002", result.getSkuId());
        // Note: Validation result depends on Gemini API availability
        // If Gemini fails, it will fall back to local validation
        assertNotNull(result.getFailedChecks());
    }

    @Test
    void testMultipleSkusValidation() {
        // Create multiple SKUs with mixed validity
        SKU validSku = createValidSku();
        SKU invalidSku = createInvalidSku();
        SKU partiallyValidSku = createPartiallyValidSku();
        
        List<SKU> skus = Arrays.asList(validSku, invalidSku, partiallyValidSku);
        ValidationResponse response = skuService.validateSkus(skus);
        
        assertNotNull(response);
        assertEquals(3, response.getTotalCount());
        assertEquals(3, response.getResults().size());
        
        // Check individual results exist
        for (ValidationResponse.SKUValidationResult result : response.getResults()) {
            assertNotNull(result.getSkuId());
            assertNotNull(result.getFailedChecks());
        }
    }

    @Test
    void testLocalValidationFallback() {
        // Test the local validation method directly
        SKU validSku = createValidSku();
        SKU invalidSku = createInvalidSku();
        
        List<String> validChecks = skuService.validateSkuLocally(validSku);
        List<String> invalidChecks = skuService.validateSkuLocally(invalidSku);
        
        assertTrue(validChecks.isEmpty());
        assertFalse(invalidChecks.isEmpty());
        assertTrue(invalidChecks.contains("Missing facet_id") || invalidChecks.contains("Empty gtin"));
    }

    @Test
    void testEmptySkuList() {
        List<SKU> emptyList = new ArrayList<>();
        ValidationResponse response = skuService.validateSkus(emptyList);
        
        assertNotNull(response);
        assertEquals(0, response.getTotalCount());
        assertEquals(0, response.getValidCount());
        assertEquals(0, response.getInvalidCount());
        assertTrue(response.getResults().isEmpty());
    }

    @Test
    void testNullSkuList() {
        ValidationResponse response = skuService.validateSkus(null);
        
        assertNotNull(response);
        assertEquals(0, response.getTotalCount());
        assertEquals(0, response.getValidCount());
        assertEquals(0, response.getInvalidCount());
        assertTrue(response.getResults().isEmpty());
    }

    // Helper methods to create test SKUs
    private SKU createValidSku() {
        SKU.ProductEnrichment enrichment = new SKU.ProductEnrichment();
        enrichment.setFacet_id("FACET001");
        enrichment.setCategory("Electronics");
        enrichment.setBrand("TechCorp");
        enrichment.setAttributes(new HashMap<>());
        
        SKU.FacetSection facetSection = new SKU.FacetSection();
        facetSection.setTransactable(true);
        enrichment.setFacetSection(facetSection);
        
        SKU.SkuFullInfo fullInfo = new SKU.SkuFullInfo();
        fullInfo.setName("Smartphone X");
        fullInfo.setDescription("Latest smartphone model");
        fullInfo.setPrice(599.99);
        fullInfo.setCurrency("USD");
        fullInfo.setAvailability("In Stock");
        fullInfo.setWeight(0.2);
        fullInfo.setImages(Arrays.asList("phone1.jpg"));
        
        SKU.Dimensions dims = new SKU.Dimensions();
        dims.setLength(15.0);
        dims.setWidth(7.5);
        dims.setHeight(0.8);
        dims.setUnit("cm");
        fullInfo.setDimensions(dims);
        
        SKU.OlifData olifData = new SKU.OlifData();
        olifData.setOrigin("China");
        olifData.setImportDate("2024-01-15");
        olifData.setComplianceCertifications(Arrays.asList("FCC", "CE"));
        
        SKU.AuditInfo auditInfo = new SKU.AuditInfo();
        auditInfo.setCreatedBy("admin");
        auditInfo.setCreatedAt("2024-01-10T10:00:00Z");
        auditInfo.setLastModifiedBy("admin");
        auditInfo.setLastModifiedAt("2024-01-15T14:30:00Z");
        
        return new SKU("SKU0001", enrichment, fullInfo, olifData, "1234567890123", true, "Warehouse A", auditInfo);
    }

    private SKU createInvalidSku() {
        SKU.ProductEnrichment enrichment = new SKU.ProductEnrichment();
        enrichment.setFacet_id(""); // Missing facet_id
        enrichment.setCategory("Clothing");
        enrichment.setBrand("FashionBrand");
        enrichment.setAttributes(new HashMap<>());
        
        SKU.FacetSection facetSection = new SKU.FacetSection();
        facetSection.setTransactable(true);
        enrichment.setFacetSection(facetSection);
        
        SKU.SkuFullInfo fullInfo = new SKU.SkuFullInfo();
        fullInfo.setName("T-Shirt");
        fullInfo.setDescription("Cotton t-shirt");
        fullInfo.setPrice(19.99);
        fullInfo.setCurrency("USD");
        fullInfo.setAvailability("In Stock");
        fullInfo.setWeight(0.15);
        fullInfo.setImages(Arrays.asList("tshirt1.jpg"));
        
        SKU.Dimensions dims = new SKU.Dimensions();
        dims.setLength(30.0);
        dims.setWidth(25.0);
        dims.setHeight(0.2);
        dims.setUnit("cm");
        fullInfo.setDimensions(dims);
        
        SKU.OlifData olifData = new SKU.OlifData();
        olifData.setOrigin("India");
        olifData.setImportDate("2024-01-20");
        olifData.setComplianceCertifications(Arrays.asList("OEKO-TEX"));
        
        SKU.AuditInfo auditInfo = new SKU.AuditInfo();
        auditInfo.setCreatedBy("user1");
        auditInfo.setCreatedAt("2024-01-18T09:00:00Z");
        auditInfo.setLastModifiedBy("user1");
        auditInfo.setLastModifiedAt("2024-01-20T11:00:00Z");
        
        return new SKU("SKU0002", enrichment, fullInfo, olifData, "", true, "Warehouse B", auditInfo); // Empty gtin
    }

    private SKU createPartiallyValidSku() {
        SKU.ProductEnrichment enrichment = new SKU.ProductEnrichment();
        enrichment.setFacet_id("FACET003");
        enrichment.setCategory("Books");
        enrichment.setBrand("BookPublisher");
        enrichment.setAttributes(new HashMap<>());
        
        SKU.FacetSection facetSection = new SKU.FacetSection();
        facetSection.setTransactable(false); // Not transactable
        enrichment.setFacetSection(facetSection);
        
        SKU.SkuFullInfo fullInfo = new SKU.SkuFullInfo();
        fullInfo.setName("Programming Guide");
        fullInfo.setDescription("Learn Java programming");
        fullInfo.setPrice(29.99);
        fullInfo.setCurrency("USD");
        fullInfo.setAvailability("In Stock");
        fullInfo.setWeight(0.5);
        fullInfo.setImages(Arrays.asList("book1.jpg"));
        
        SKU.Dimensions dims = new SKU.Dimensions();
        dims.setLength(23.0);
        dims.setWidth(18.0);
        dims.setHeight(2.0);
        dims.setUnit("cm");
        fullInfo.setDimensions(dims);
        
        // Missing olifData
        
        SKU.AuditInfo auditInfo = new SKU.AuditInfo();
        auditInfo.setCreatedBy("editor");
        auditInfo.setCreatedAt("2024-01-05T08:00:00Z");
        auditInfo.setLastModifiedBy("editor");
        auditInfo.setLastModifiedAt("2024-01-12T16:00:00Z");
        
        return new SKU("SKU0003", enrichment, fullInfo, null, "9876543210987", false, "Warehouse C", auditInfo); // Missing olifData
    }
}
