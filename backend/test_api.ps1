# Test API Endpoints
$baseUrl = "http://localhost:8000/api"

Write-Host "=== Testing Public Endpoints ===" -ForegroundColor Green

# Test Gold Prices
Write-Host "`n1. Testing Gold Prices..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/gold-prices/current" -Method Get
    Write-Host "✓ Gold Prices: SUCCESS" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "✗ Gold Prices: FAILED - $($_.Exception.Message)" -ForegroundColor Red
}

# Test Size Conversion
Write-Host "`n2. Testing Size Conversion..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/size-conversion" -Method Get
    Write-Host "✓ Size Conversion: SUCCESS" -ForegroundColor Green
    Write-Host "Found $($response.data.Count) size entries"
} catch {
    Write-Host "✗ Size Conversion: FAILED - $($_.Exception.Message)" -ForegroundColor Red
}

# Test Register
Write-Host "`n3. Testing User Registration..." -ForegroundColor Yellow
$randomNum = Get-Random -Minimum 1000 -Maximum 9999
$registerBody = @{
    name = "Test User $randomNum"
    email = "test$randomNum@example.com"
    password = "password123"
    password_confirmation = "password123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/register" -Method Post -Body $registerBody -ContentType "application/json"
    Write-Host "✓ Registration: SUCCESS" -ForegroundColor Green
    $token = $response.token
    Write-Host "Token received: $($token.Substring(0, 20))..."
} catch {
    Write-Host "✗ Registration: FAILED - $($_.Exception.Message)" -ForegroundColor Red
    $token = $null
}

if ($token) {
    Write-Host "`n=== Testing Authenticated Endpoints ===" -ForegroundColor Green
    $headers = @{
        "Authorization" = "Bearer $token"
        "Accept" = "application/json"
    }

    # Test Get User
    Write-Host "`n4. Testing Get User..." -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/user" -Method Get -Headers $headers
        Write-Host "✓ Get User: SUCCESS" -ForegroundColor Green
        Write-Host "User: $($response.name) - $($response.email)"
    } catch {
        Write-Host "✗ Get User: FAILED - $($_.Exception.Message)" -ForegroundColor Red
    }

    # Test Save Measurement
    Write-Host "`n5. Testing Save Measurement..." -ForegroundColor Yellow
    $measurementBody = @{
        type = "ring"
        diameter_mm = 18.5
        notes = "Test measurement"
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/measurements" -Method Post -Body $measurementBody -ContentType "application/json" -Headers $headers
        Write-Host "✓ Save Measurement: SUCCESS" -ForegroundColor Green
        Write-Host "Measurement ID: $($response.data.id)"
    } catch {
        Write-Host "✗ Save Measurement: FAILED - $($_.Exception.Message)" -ForegroundColor Red
    }

    # Test Get Measurements
    Write-Host "`n6. Testing Get Measurements..." -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/measurements" -Method Get -Headers $headers
        Write-Host "✓ Get Measurements: SUCCESS" -ForegroundColor Green
        Write-Host "Found $($response.data.Count) measurements"
    } catch {
        Write-Host "✗ Get Measurements: FAILED - $($_.Exception.Message)" -ForegroundColor Red
    }

    # Test Calculate Price
    Write-Host "`n7. Testing Calculate Gold Price..." -ForegroundColor Yellow
    $priceBody = @{
        weight_grams = 10.5
        purity = "18k"
        making_charges_percent = 15
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/calculate-price" -Method Post -Body $priceBody -ContentType "application/json" -Headers $headers
        Write-Host "✓ Calculate Price: SUCCESS" -ForegroundColor Green
        Write-Host "Total Value: $($response.data.total_value) $($response.data.currency)"
    } catch {
        Write-Host "✗ Calculate Price: FAILED - $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "=== Testing Complete ===" -ForegroundColor Green

