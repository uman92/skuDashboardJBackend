package com.example.demo.dto;

import java.util.List;

public class ValidationResponse {

    private List<SKUValidationResult> results;
    private int totalCount;
    private int validCount;
    private int invalidCount;

    public ValidationResponse() {
    }

    public ValidationResponse(List<SKUValidationResult> results, int totalCount, int validCount, int invalidCount) {
        this.results = results;
        this.totalCount = totalCount;
        this.validCount = validCount;
        this.invalidCount = invalidCount;
    }

    public List<SKUValidationResult> getResults() {
        return results;
    }

    public void setResults(List<SKUValidationResult> results) {
        this.results = results;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getValidCount() {
        return validCount;
    }

    public void setValidCount(int validCount) {
        this.validCount = validCount;
    }

    public int getInvalidCount() {
        return invalidCount;
    }

    public void setInvalidCount(int invalidCount) {
        this.invalidCount = invalidCount;
    }

    public static class SKUValidationResult {
        private String skuId;
        private boolean valid;
        private List<String> failedChecks;

        public SKUValidationResult() {
        }

        public SKUValidationResult(String skuId, boolean valid, List<String> failedChecks) {
            this.skuId = skuId;
            this.valid = valid;
            this.failedChecks = failedChecks;
        }

        public String getSkuId() {
            return skuId;
        }

        public void setSkuId(String skuId) {
            this.skuId = skuId;
        }

        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public List<String> getFailedChecks() {
            return failedChecks;
        }

        public void setFailedChecks(List<String> failedChecks) {
            this.failedChecks = failedChecks;
        }
    }
}


