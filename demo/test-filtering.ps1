# Test Business Validation Error Filtering
# This script demonstrates how technical messages are filtered out

Write-Host "=== Testing Business Validation Error Filtering ===" -ForegroundColor Green

# Base URL
$baseUrl = "http://localhost:8080"

# Test 1: Check if service is running
Write-Host "`n1. Testing service availability..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/" -Method GET -TimeoutSec 10
    Write-Host "✓ Service is running: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "✗ Service is not running. Please start the application first." -ForegroundColor Red
    Write-Host "Run: mvn spring-boot:run" -ForegroundColor Cyan
    exit 1
}

# Test 2: Get sample SKUs
Write-Host "`n2. Getting sample SKUs..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/sample-skus" -Method GET -TimeoutSec 10
    $sampleSkus = $response.Content | ConvertFrom-Json
    Write-Host "✓ Retrieved $($sampleSkus.Count) sample SKUs" -ForegroundColor Green
} catch {
    Write-Host "✗ Failed to get sample SKUs: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 3: Create a test SKU with known validation failures
Write-Host "`n3. Creating test SKU with validation failures..." -ForegroundColor Yellow

$testSku = @{
    skuId = "TEST_FILTER_001"
    productEnrichment = @{
        facet_id = ""  # This will fail validation
        facetSection = @{
            transactable = $true
        }
        category = "Test Category"
        brand = "Test Brand"
        attributes = @{}
    }
    sku_full_info = @{
        name = "Test Product"
        description = "Test Description"
        price = 99.99
        currency = "USD"
        availability = "In Stock"
        weight = 1.0
        dimensions = @{
            length = 10.0
            width = 5.0
            height = 2.0
            unit = "cm"
        }
        images = @("test1.jpg")
    }
    olifData = @{
        origin = "Test Origin"
        importDate = "2024-01-01"
        complianceCertifications = @("TEST")
    }
    gtin = ""  # This will fail validation
    mtep_substitutions_allowed = $null  # This will fail validation
    warehouse = "Test Warehouse"
    auditInfo = @{
        createdBy = "test_user"
        createdAt = "2024-01-01T00:00:00Z"
        lastModifiedBy = "test_user"
        lastModifiedAt = "2024-01-01T00:00:00Z"
    }
}

Write-Host "✓ Created test SKU with known validation failures:" -ForegroundColor Green
Write-Host "  - Empty facet_id" -ForegroundColor Yellow
Write-Host "  - Empty gtin" -ForegroundColor Yellow
Write-Host "  - Missing mtep_substitutions_allowed" -ForegroundColor Yellow

# Test 4: Validate the test SKU
Write-Host "`n4. Validating test SKU to trigger local validation..." -ForegroundColor Yellow
try {
    $requestBody = @($testSku) | ConvertTo-Json -Depth 10
    
    $response = Invoke-WebRequest -Uri "$baseUrl/validateSkus" -Method POST -Body $requestBody -ContentType "application/json" -TimeoutSec 30
    $validationResult = $response.Content | ConvertFrom-Json
    
    Write-Host "✓ Validation completed:" -ForegroundColor Green
    Write-Host "  - Total SKUs: $($validationResult.totalCount)" -ForegroundColor White
    Write-Host "  - Valid: $($validationResult.validCount)" -ForegroundColor Green
    Write-Host "  - Invalid: $($validationResult.invalidCount)" -ForegroundColor Red
    
    # Show the validation result
    foreach ($result in $validationResult.results) {
        Write-Host "`n  SKU: $($result.skuId)" -ForegroundColor Cyan
        Write-Host "  Status: $(if ($result.valid) { 'VALID' } else { 'INVALID' })" -ForegroundColor $(if ($result.valid) { 'Green' } else { 'Red' })
        
        if (-not $result.valid -and $result.failedChecks) {
            Write-Host "  All Failure Reasons:" -ForegroundColor Yellow
            foreach ($check in $result.failedChecks) {
                Write-Host "    - $check" -ForegroundColor White
            }
        }
    }
} catch {
    Write-Host "✗ Failed to validate test SKU: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 5: Check what was stored in the database
Write-Host "`n5. Checking database storage..." -ForegroundColor Yellow
try {
    # Wait a moment for database operations to complete
    Start-Sleep -Seconds 2
    
    # Check if the SKU exists in failed_skus
    $response = Invoke-WebRequest -Uri "$baseUrl/api/sku-data/failed" -Method GET -TimeoutSec 10
    $failedSkus = $response.Content | ConvertFrom-Json
    
    $testSkuInDb = $failedSkus | Where-Object { $_.skuId -eq "TEST_FILTER_001" }
    
    if ($testSkuInDb) {
        Write-Host "✓ Test SKU found in database:" -ForegroundColor Green
        Write-Host "  - SKU ID: $($testSkuInDb.skuId)" -ForegroundColor White
        Write-Host "  - Validation Method: $($testSkuInDb.validationMethod)" -ForegroundColor White
        Write-Host "  - Stored Failure Reasons: $($testSkuInDb.failureReasons)" -ForegroundColor White
        
        # Parse the JSON failure reasons
        try {
            $storedReasons = $testSkuInDb.failureReasons | ConvertFrom-Json
            Write-Host "  - Parsed Failure Reasons:" -ForegroundColor Cyan
            foreach ($reason in $storedReasons) {
                Write-Host "    - $reason" -ForegroundColor White
            }
            
            # Verify that technical messages were filtered out
            $technicalMessages = $storedReasons | Where-Object { 
                $_ -like "*Gemini API*" -or 
                $_ -like "*overloaded*" -or 
                $_ -like "*authentication*" -or 
                $_ -like "*rate limit*" -or
                $_ -like "*fallback*" -or
                $_ -like "*try again*" -or
                $_ -like "*check your api key*"
            }
            
            if ($technicalMessages.Count -eq 0) {
                Write-Host "  ✓ Technical messages successfully filtered out!" -ForegroundColor Green
            } else {
                Write-Host "  ✗ Technical messages still present: $technicalMessages" -ForegroundColor Red
            }
            
            # Verify that business validation errors are present
            $businessErrors = $storedReasons | Where-Object { 
                $_ -like "*Missing facet_id*" -or 
                $_ -like "*Empty gtin*" -or
                $_ -like "*Missing mtep_substitutions_allowed*"
            }
            
            if ($businessErrors.Count -gt 0) {
                Write-Host "  ✓ Business validation errors preserved: $businessErrors" -ForegroundColor Green
            } else {
                Write-Host "  ✗ No business validation errors found" -ForegroundColor Red
            }
            
        } catch {
            Write-Host "  ✗ Failed to parse failure reasons JSON: $($_.Exception.Message)" -ForegroundColor Red
        }
    } else {
        Write-Host "✗ Test SKU not found in database" -ForegroundColor Red
    }
} catch {
    Write-Host "✗ Failed to check database: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== Filtering Test Complete ===" -ForegroundColor Green
Write-Host "`nSummary:" -ForegroundColor Cyan
Write-Host "  - Technical messages (Gemini API errors, fallback indicators) are filtered out" -ForegroundColor White
Write-Host "  - Only business validation errors are stored in the database" -ForegroundColor White
Write-Host "  - This keeps the failed_skus table clean and focused on actual validation issues" -ForegroundColor White

