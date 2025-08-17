package com.example.demo.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "failed_skus")
public class FailedSKU {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "sku_id", nullable = false, unique = true)
    private String skuId;

    @Column(name = "validation_timestamp", nullable = false)
    private LocalDateTime validationTimestamp;

    @Column(name = "validation_method", nullable = false)
    private String validationMethod; // "GEMINI" or "LOCAL_FALLBACK"

    @Column(name = "failure_reasons", length = 2000, nullable = false)
    private String failureReasons; // JSON array of failure reasons

    @Column(name = "facet_id")
    private String facetId;

    @Column(name = "category")
    private String category;

    @Column(name = "brand")
    private String brand;

    @Column(name = "transactable")
    private Boolean transactable;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "price")
    private Double price;

    @Column(name = "currency")
    private String currency;

    @Column(name = "availability")
    private String availability;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "length")
    private Double length;

    @Column(name = "width")
    private Double width;

    @Column(name = "height")
    private Double height;

    @Column(name = "unit")
    private String unit;

    @Column(name = "origin")
    private String origin;

    @Column(name = "import_date")
    private String importDate;

    @Column(name = "gtin")
    private String gtin;

    @Column(name = "mtep_substitutions_allowed")
    private Boolean mtepSubstitutionsAllowed;

    @Column(name = "warehouse")
    private String warehouse;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    @Column(name = "last_modified_at")
    private String lastModifiedAt;

    @Column(name = "compliance_certifications", length = 1000)
    private String complianceCertifications;

    @Column(name = "images", length = 1000)
    private String images;

    @Column(name = "attributes", length = 2000)
    private String attributes;

    // Constructors
    public FailedSKU() {
        this.validationTimestamp = LocalDateTime.now();
    }

    public FailedSKU(String skuId, String validationMethod, String failureReasons) {
        this();
        this.skuId = skuId;
        this.validationMethod = validationMethod;
        this.failureReasons = failureReasons;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public LocalDateTime getValidationTimestamp() {
        return validationTimestamp;
    }

    public void setValidationTimestamp(LocalDateTime validationTimestamp) {
        this.validationTimestamp = validationTimestamp;
    }

    public String getValidationMethod() {
        return validationMethod;
    }

    public void setValidationMethod(String validationMethod) {
        this.validationMethod = validationMethod;
    }

    public String getFailureReasons() {
        return failureReasons;
    }

    public void setFailureReasons(String failureReasons) {
        this.failureReasons = failureReasons;
    }

    public String getFacetId() {
        return facetId;
    }

    public void setFacetId(String facetId) {
        this.facetId = facetId;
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

    public Boolean getTransactable() {
        return transactable;
    }

    public void setTransactable(Boolean transactable) {
        this.transactable = transactable;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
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

    public String getGtin() {
        return gtin;
    }

    public void setGtin(String gtin) {
        this.gtin = gtin;
    }

    public Boolean getMtepSubstitutionsAllowed() {
        return mtepSubstitutionsAllowed;
    }

    public void setMtepSubstitutionsAllowed(Boolean mtepSubstitutionsAllowed) {
        this.mtepSubstitutionsAllowed = mtepSubstitutionsAllowed;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(String warehouse) {
        this.warehouse = warehouse;
    }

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

    public String getComplianceCertifications() {
        return complianceCertifications;
    }

    public void setComplianceCertifications(String complianceCertifications) {
        this.complianceCertifications = complianceCertifications;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getAttributes() {
        return attributes;
    }

    public void setAttributes(String attributes) {
        this.attributes = attributes;
    }
}

