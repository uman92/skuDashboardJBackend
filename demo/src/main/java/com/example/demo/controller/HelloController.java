package com.example.demo.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.SKU;

@RestController
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return "SKU Validation Service is running! Use POST /validateSkus to validate SKUs.";
    }

    @GetMapping("/sample-skus")
    public List<SKU> getSampleSkus() {
        List<SKU> sampleSkus = new ArrayList<>();
        
        // Sample SKU 1 - Valid
        SKU.ProductEnrichment enrichment1 = new SKU.ProductEnrichment();
        enrichment1.setFacet_id("FACET001");
        enrichment1.setCategory("Electronics");
        enrichment1.setBrand("TechCorp");
        enrichment1.setAttributes(new HashMap<>());
        
        SKU.FacetSection facetSection1 = new SKU.FacetSection();
        facetSection1.setTransactable(true);
        enrichment1.setFacetSection(facetSection1);
        
        SKU.SkuFullInfo fullInfo1 = new SKU.SkuFullInfo();
        fullInfo1.setName("Smartphone X");
        fullInfo1.setDescription("Latest smartphone model");
        fullInfo1.setPrice(599.99);
        fullInfo1.setCurrency("USD");
        fullInfo1.setAvailability("In Stock");
        fullInfo1.setWeight(0.2);
        fullInfo1.setImages(Arrays.asList("phone1.jpg", "phone2.jpg"));
        
        SKU.Dimensions dims1 = new SKU.Dimensions();
        dims1.setLength(15.0);
        dims1.setWidth(7.5);
        dims1.setHeight(0.8);
        dims1.setUnit("cm");
        fullInfo1.setDimensions(dims1);
        
        SKU.OlifData olifData1 = new SKU.OlifData();
        olifData1.setOrigin("China");
        olifData1.setImportDate("2024-01-15");
        olifData1.setComplianceCertifications(Arrays.asList("FCC", "CE"));
        
        SKU.AuditInfo auditInfo1 = new SKU.AuditInfo();
        auditInfo1.setCreatedBy("admin");
        auditInfo1.setCreatedAt("2024-01-10T10:00:00Z");
        auditInfo1.setLastModifiedBy("admin");
        auditInfo1.setLastModifiedAt("2024-01-15T14:30:00Z");
        
        SKU sku1 = new SKU("SKU0001", enrichment1, fullInfo1, olifData1, "1234567890123", true, "Warehouse A", auditInfo1);
        sampleSkus.add(sku1);
        
        // Sample SKU 2 - Invalid (missing facet_id, empty gtin)
        SKU.ProductEnrichment enrichment2 = new SKU.ProductEnrichment();
        enrichment2.setFacet_id(""); // Missing facet_id
        enrichment2.setCategory("Clothing");
        enrichment2.setBrand("FashionBrand");
        enrichment2.setAttributes(new HashMap<>());
        
        SKU.FacetSection facetSection2 = new SKU.FacetSection();
        facetSection2.setTransactable(true);
        enrichment2.setFacetSection(facetSection2);
        
        SKU.SkuFullInfo fullInfo2 = new SKU.SkuFullInfo();
        fullInfo2.setName("T-Shirt");
        fullInfo2.setDescription("Cotton t-shirt");
        fullInfo2.setPrice(19.99);
        fullInfo2.setCurrency("USD");
        fullInfo2.setAvailability("In Stock");
        fullInfo2.setWeight(0.15);
        fullInfo2.setImages(Arrays.asList("tshirt1.jpg"));
        
        SKU.Dimensions dims2 = new SKU.Dimensions();
        dims2.setLength(30.0);
        dims2.setWidth(25.0);
        dims2.setHeight(0.2);
        dims2.setUnit("cm");
        fullInfo2.setDimensions(dims2);
        
        SKU.OlifData olifData2 = new SKU.OlifData();
        olifData2.setOrigin("India");
        olifData2.setImportDate("2024-01-20");
        olifData2.setComplianceCertifications(Arrays.asList("OEKO-TEX"));
        
        SKU.AuditInfo auditInfo2 = new SKU.AuditInfo();
        auditInfo2.setCreatedBy("user1");
        auditInfo2.setCreatedAt("2024-01-18T09:00:00Z");
        auditInfo2.setLastModifiedBy("user1");
        auditInfo2.setLastModifiedAt("2024-01-20T11:00:00Z");
        
        SKU sku2 = new SKU("SKU0002", enrichment2, fullInfo2, olifData2, "", true, "Warehouse B", auditInfo2); // Empty gtin
        sampleSkus.add(sku2);
        
        // Sample SKU 3 - Invalid (missing olifData, not transactable)
        SKU.ProductEnrichment enrichment3 = new SKU.ProductEnrichment();
        enrichment3.setFacet_id("FACET003");
        enrichment3.setCategory("Books");
        enrichment3.setBrand("BookPublisher");
        enrichment3.setAttributes(new HashMap<>());
        
        SKU.FacetSection facetSection3 = new SKU.FacetSection();
        facetSection3.setTransactable(false); // Not transactable
        enrichment3.setFacetSection(facetSection3);
        
        SKU.SkuFullInfo fullInfo3 = new SKU.SkuFullInfo();
        fullInfo3.setName("Programming Guide");
        fullInfo3.setDescription("Learn Java programming");
        fullInfo3.setPrice(29.99);
        fullInfo3.setCurrency("USD");
        fullInfo3.setAvailability("In Stock");
        fullInfo3.setWeight(0.5);
        fullInfo3.setImages(Arrays.asList("book1.jpg"));
        
        SKU.Dimensions dims3 = new SKU.Dimensions();
        dims3.setLength(23.0);
        dims3.setWidth(18.0);
        dims3.setHeight(2.0);
        dims3.setUnit("cm");
        fullInfo3.setDimensions(dims3);
        
        // Missing olifData
        
        SKU.AuditInfo auditInfo3 = new SKU.AuditInfo();
        auditInfo3.setCreatedBy("editor");
        auditInfo3.setCreatedAt("2024-01-05T08:00:00Z");
        auditInfo3.setLastModifiedBy("editor");
        auditInfo3.setLastModifiedAt("2024-01-12T16:00:00Z");
        
        SKU sku3 = new SKU("SKU0003", enrichment3, fullInfo3, null, "9876543210987", false, "Warehouse C", auditInfo3); // Missing olifData
        sampleSkus.add(sku3);
        
        return sampleSkus;
    }
}
