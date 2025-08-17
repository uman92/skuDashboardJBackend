package com.example.demo.dto;

import java.util.List;
import java.util.Map;

public class SKU {

    private String skuId;
    private ProductEnrichment productEnrichment;
    private SkuFullInfo sku_full_info;
    private OlifData olifData;
    private String gtin;
    private Boolean mtep_substitutions_allowed;
    private String warehouse;
    private AuditInfo auditInfo;

    public SKU() {
    }

    public SKU(String skuId, ProductEnrichment productEnrichment, SkuFullInfo sku_full_info, 
                OlifData olifData, String gtin, Boolean mtep_substitutions_allowed, 
                String warehouse, AuditInfo auditInfo) {
        this.skuId = skuId;
        this.productEnrichment = productEnrichment;
        this.sku_full_info = sku_full_info;
        this.olifData = olifData;
        this.gtin = gtin;
        this.mtep_substitutions_allowed = mtep_substitutions_allowed;
        this.warehouse = warehouse;
        this.auditInfo = auditInfo;
    }

    // Getters and Setters
    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public ProductEnrichment getProductEnrichment() {
        return productEnrichment;
    }

    public void setProductEnrichment(ProductEnrichment productEnrichment) {
        this.productEnrichment = productEnrichment;
    }

    public SkuFullInfo getSku_full_info() {
        return sku_full_info;
    }

    public void setSku_full_info(SkuFullInfo sku_full_info) {
        this.sku_full_info = sku_full_info;
    }

    public OlifData getOlifData() {
        return olifData;
    }

    public void setOlifData(OlifData olifData) {
        this.olifData = olifData;
    }

    public String getGtin() {
        return gtin;
    }

    public void setGtin(String gtin) {
        this.gtin = gtin;
    }

    public Boolean getMtep_substitutions_allowed() {
        return mtep_substitutions_allowed;
    }

    public void setMtep_substitutions_allowed(Boolean mtep_substitutions_allowed) {
        this.mtep_substitutions_allowed = mtep_substitutions_allowed;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(String warehouse) {
        this.warehouse = warehouse;
    }

    public AuditInfo getAuditInfo() {
        return auditInfo;
    }

    public void setAuditInfo(AuditInfo auditInfo) {
        this.auditInfo = auditInfo;
    }

    // Inner classes for nested structures
    public static class ProductEnrichment {
        private String facet_id;
        private FacetSection facetSection;
        private String category;
        private String brand;
        private Map<String, Object> attributes;

        public ProductEnrichment() {
        }

        public ProductEnrichment(String facet_id, FacetSection facetSection, String category, String brand, Map<String, Object> attributes) {
            this.facet_id = facet_id;
            this.facetSection = facetSection;
            this.category = category;
            this.brand = brand;
            this.attributes = attributes;
        }

        // Getters and Setters
        public String getFacet_id() {
            return facet_id;
        }

        public void setFacet_id(String facet_id) {
            this.facet_id = facet_id;
        }

        public FacetSection getFacetSection() {
            return facetSection;
        }

        public void setFacetSection(FacetSection facetSection) {
            this.facetSection = facetSection;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getBrand() {
            return brand;
        }

        public void setBrand(String brand) {
            this.brand = brand;
        }

        public Map<String, Object> getAttributes() {
            return attributes;
        }

        public void setAttributes(Map<String, Object> attributes) {
            this.attributes = attributes;
        }
    }

    public static class FacetSection {
        private Boolean transactable;

        public FacetSection() {
        }

        public FacetSection(Boolean transactable) {
            this.transactable = transactable;
        }

        public Boolean getTransactable() {
            return transactable;
        }

        public void setTransactable(Boolean transactable) {
            this.transactable = transactable;
        }
    }

    public static class SkuFullInfo {
        private String name;
        private String description;
        private Double price;
        private String currency;
        private String availability;
        private Double weight;
        private Dimensions dimensions;
        private List<String> images;

        public SkuFullInfo() {
        }

        public SkuFullInfo(String name, String description, Double price, String currency, 
                          String availability, Double weight, Dimensions dimensions, List<String> images) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.currency = currency;
            this.availability = availability;
            this.weight = weight;
            this.dimensions = dimensions;
            this.images = images;
        }

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public String getAvailability() {
            return availability;
        }

        public void setAvailability(String availability) {
            this.availability = availability;
        }

        public Double getWeight() {
            return weight;
        }

        public void setWeight(Double weight) {
            this.weight = weight;
        }

        public Dimensions getDimensions() {
            return dimensions;
        }

        public void setDimensions(Dimensions dimensions) {
            this.dimensions = dimensions;
        }

        public List<String> getImages() {
            return images;
        }

        public void setImages(List<String> images) {
            this.images = images;
        }
    }

    public static class Dimensions {
        private Double length;
        private Double width;
        private Double height;
        private String unit;

        public Dimensions() {
        }

        public Dimensions(Double length, Double width, Double height, String unit) {
            this.length = length;
            this.width = width;
            this.height = height;
            this.unit = unit;
        }

        // Getters and Setters
        public Double getLength() {
            return length;
        }

        public void setLength(Double length) {
            this.length = length;
        }

        public Double getWidth() {
            return width;
        }

        public void setWidth(Double width) {
            this.width = width;
        }

        public Double getHeight() {
            return height;
        }

        public void setHeight(Double height) {
            this.height = height;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }
    }

    public static class OlifData {
        private String origin;
        private String importDate;
        private List<String> complianceCertifications;

        public OlifData() {
        }

        public OlifData(String origin, String importDate, List<String> complianceCertifications) {
            this.origin = origin;
            this.importDate = importDate;
            this.complianceCertifications = complianceCertifications;
        }

        // Getters and Setters
        public String getOrigin() {
            return origin;
        }

        public void setOrigin(String origin) {
            this.origin = origin;
        }

        public String getImportDate() {
            return importDate;
        }

        public void setImportDate(String importDate) {
            this.importDate = importDate;
        }

        public List<String> getComplianceCertifications() {
            return complianceCertifications;
        }

        public void setComplianceCertifications(List<String> complianceCertifications) {
            this.complianceCertifications = complianceCertifications;
        }
    }

    public static class AuditInfo {
        private String createdBy;
        private String createdAt;
        private String lastModifiedBy;
        private String lastModifiedAt;

        public AuditInfo() {
        }

        public AuditInfo(String createdBy, String createdAt, String lastModifiedBy, String lastModifiedAt) {
            this.createdBy = createdBy;
            this.createdAt = createdAt;
            this.lastModifiedBy = lastModifiedBy;
            this.lastModifiedAt = lastModifiedAt;
        }

        // Getters and Setters
        public String getCreatedBy() {
            return createdBy;
        }

        public void setCreatedBy(String createdBy) {
            this.createdBy = createdBy;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getLastModifiedBy() {
            return lastModifiedBy;
        }

        public void setLastModifiedBy(String lastModifiedBy) {
            this.lastModifiedBy = lastModifiedBy;
        }

        public String getLastModifiedAt() {
            return lastModifiedAt;
        }

        public void setLastModifiedAt(String lastModifiedAt) {
            this.lastModifiedAt = lastModifiedAt;
        }
    }
}


