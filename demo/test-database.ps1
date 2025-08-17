# Test Database Functionality Script
# This script tests the new SKU storage and retrieval endpoints

Write-Host "=== Testing SKU Database Functionality ===" -ForegroundColor Green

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
}

# Test 3: Validate a few SKUs to populate the database
Write-Host "`n3. Validating SKUs to populate database..." -ForegroundColor Yellow
try {
    # Take first 3 SKUs for testing
    $testSkus = $sampleSkus[0..2]
    $requestBody = $testSkus | ConvertTo-Json -Depth 10
    
    $response = Invoke-WebRequest -Uri "$baseUrl/validateSkus" -Method POST -Body $requestBody -ContentType "application/json" -TimeoutSec 30
    $validationResult = $response.Content | ConvertFrom-Json
    
    Write-Host "✓ Validated $($validationResult.totalCount) SKUs:" -ForegroundColor Green
    Write-Host "  - Valid: $($validationResult.validCount)" -ForegroundColor Green
    Write-Host "  - Invalid: $($validationResult.invalidCount)" -ForegroundColor Green
    
    # Show individual results
    foreach ($result in $validationResult.results) {
        $status = if ($result.valid) { "✓ VALID" } else { "✗ INVALID" }
        $color = if ($result.valid) { "Green" } else { "Red" }
        Write-Host "  $status $($result.skuId)" -ForegroundColor $color
        if (-not $result.valid -and $result.failedChecks) {
            foreach ($check in $result.failedChecks) {
                Write-Host "    - $check" -ForegroundColor Yellow
            }
        }
    }
} catch {
    Write-Host "✗ Failed to validate SKUs: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Check database statistics
Write-Host "`n4. Checking database statistics..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/api/sku-data/statistics" -Method GET -TimeoutSec 10
    $stats = $response.Content | ConvertFrom-Json
    
    Write-Host "✓ Database Statistics:" -ForegroundColor Green
    Write-Host "  - Total Processed: $($stats.totalProcessed)" -ForegroundColor Cyan
    Write-Host "  - Total Validated: $($stats.totalValidated)" -ForegroundColor Green
    Write-Host "  - Total Failed: $($stats.totalFailed)" -ForegroundColor Red
    Write-Host "  - Gemini Validated: $($stats.geminiValidated)" -ForegroundColor Blue
    Write-Host "  - Local Fallback Validated: $($stats.localValidated)" -ForegroundColor Blue
    Write-Host "  - Gemini Failed: $($stats.geminiFailed)" -ForegroundColor Blue
    Write-Host "  - Local Fallback Failed: $($stats.localFailed)" -ForegroundColor Blue
} catch {
    Write-Host "✗ Failed to get statistics: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Get all validated SKUs
Write-Host "`n5. Retrieving all validated SKUs..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/api/sku-data/validated" -Method GET -TimeoutSec 10
    $validatedSkus = $response.Content | ConvertFrom-Json
    
    Write-Host "✓ Retrieved $($validatedSkus.Count) validated SKUs from database" -ForegroundColor Green
    if ($validatedSkus.Count -gt 0) {
        Write-Host "  First validated SKU:" -ForegroundColor Cyan
        Write-Host "    - SKU ID: $($validatedSkus[0].skuId)" -ForegroundColor White
        Write-Host "    - Method: $($validatedSkus[0].validationMethod)" -ForegroundColor White
        Write-Host "    - Category: $($validatedSkus[0].category)" -ForegroundColor White
        Write-Host "    - Product: $($validatedSkus[0].productName)" -ForegroundColor White
    }
} catch {
    Write-Host "✗ Failed to get validated SKUs: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 6: Get all failed SKUs
Write-Host "`n6. Retrieving all failed SKUs..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/api/sku-data/failed" -Method GET -TimeoutSec 10
    $failedSkus = $response.Content | ConvertFrom-Json
    
    Write-Host "✓ Retrieved $($failedSkus.Count) failed SKUs from database" -ForegroundColor Green
    if ($failedSkus.Count -gt 0) {
        Write-Host "  First failed SKU:" -ForegroundColor Cyan
        Write-Host "    - SKU ID: $($failedSkus[0].skuId)" -ForegroundColor White
        Write-Host "    - Method: $($failedSkus[0].validationMethod)" -ForegroundColor White
        Write-Host "    - Category: $($failedSkus[0].category)" -ForegroundColor White
        Write-Host "    - Product: $($failedSkus[0].productName)" -ForegroundColor White
        Write-Host "    - Failure Reasons: $($failedSkus[0].failureReasons)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ Failed to get failed SKUs: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 7: Check if specific SKU exists
Write-Host "`n7. Checking if specific SKU exists..." -ForegroundColor Yellow
if ($sampleSkus.Count -gt 0) {
    $testSkuId = $sampleSkus[0].skuId
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl/api/sku-data/exists/$testSkuId" -Method GET -TimeoutSec 10
        $exists = $response.Content | ConvertFrom-Json
        
        if ($exists) {
            Write-Host "✓ SKU $testSkuId exists in database" -ForegroundColor Green
        } else {
            Write-Host "✗ SKU $testSkuId does not exist in database" -ForegroundColor Red
        }
    } catch {
        Write-Host "✗ Failed to check SKU existence: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n=== Database Testing Complete ===" -ForegroundColor Green
Write-Host "`nAvailable API Endpoints:" -ForegroundColor Cyan
Write-Host "  - GET /api/sku-data/validated - All validated SKUs" -ForegroundColor White
Write-Host "  - GET /api/sku-data/failed - All failed SKUs" -ForegroundColor White
Write-Host "  - GET /api/sku-data/statistics - Validation statistics" -ForegroundColor White
Write-Host "  - GET /api/sku-data/validated/{skuId} - Specific validated SKU" -ForegroundColor White
Write-Host "  - GET /api/sku-data/failed/{skuId} - Specific failed SKU" -ForegroundColor White
Write-Host "  - GET /api/sku-data/exists/{skuId} - Check SKU existence" -ForegroundColor White
Write-Host "  - GET /api/sku-data/validated/category/{category} - Validated SKUs by category" -ForegroundColor White
Write-Host "  - GET /api/sku-data/failed/category/{category} - Failed SKUs by category" -ForegroundColor White
Write-Host "  - GET /api/sku-data/validated/method/{method} - Validated SKUs by validation method" -ForegroundColor White
Write-Host "  - GET /api/sku-data/failed/method/{method} - Failed SKUs by validation method" -ForegroundColor White

