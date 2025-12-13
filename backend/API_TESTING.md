# API Testing Guide

## Base URL
```
http://localhost:8000/api
```

## 1. Public Endpoints (No Authentication Required)

### Register User
```bash
curl -X POST http://localhost:8000/api/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "password123",
    "password_confirmation": "password123"
  }'
```

### Login
```bash
curl -X POST http://localhost:8000/api/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

**Response will include a `token` - save this for authenticated requests!**

### Get Current Gold Prices
```bash
curl -X GET http://localhost:8000/api/gold-prices/current
```

### Get Size Conversion Chart
```bash
curl -X GET http://localhost:8000/api/size-conversion
```

---

## 2. Protected Endpoints (Require Authentication Token)

**Replace `YOUR_TOKEN_HERE` with the token from login response**

### Get Authenticated User
```bash
curl -X GET http://localhost:8000/api/user \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Logout
```bash
curl -X POST http://localhost:8000/api/logout \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Save Measurement (Ring)
```bash
curl -X POST http://localhost:8000/api/measurements \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "type": "ring",
    "diameter_mm": 18.5,
    "notes": "My ring measurement"
  }'
```

### Save Measurement (Bracelet)
```bash
curl -X POST http://localhost:8000/api/measurements \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "type": "bracelet",
    "wrist_circumference_cm": 16.5,
    "fit_type": "comfortable",
    "notes": "My bracelet measurement"
  }'
```

### Get User Measurements
```bash
curl -X GET http://localhost:8000/api/measurements \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Get User Measurements (Filtered by Type)
```bash
curl -X GET "http://localhost:8000/api/measurements?type=ring" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Get Single Measurement
```bash
curl -X GET http://localhost:8000/api/measurements/1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Delete Measurement
```bash
curl -X DELETE http://localhost:8000/api/measurements/1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Get Gold Price History
```bash
curl -X GET "http://localhost:8000/api/gold-prices/history?purity=24k&days=30" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Calculate Gold Price
```bash
curl -X POST http://localhost:8000/api/calculate-price \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "weight_grams": 10.5,
    "purity": "18k",
    "making_charges_percent": 15
  }'
```

### Get Products List
```bash
curl -X GET http://localhost:8000/api/products \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Get Products with Filters
```bash
curl -X GET "http://localhost:8000/api/products?type=ring&purity=18k&min_weight=5&max_weight=20" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Get Single Product
```bash
curl -X GET http://localhost:8000/api/products/1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

---

## 3. Admin Endpoints (Require Admin Role)

### Get All Products (Admin)
```bash
curl -X GET http://localhost:8000/api/admin/products \
  -H "Authorization: Bearer ADMIN_TOKEN_HERE" \
  -H "Accept: application/json"
```

### Create Product (Admin)
```bash
curl -X POST http://localhost:8000/api/admin/products \
  -H "Authorization: Bearer ADMIN_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "name": "Gold Ring",
    "description": "Beautiful 18k gold ring",
    "type": "ring",
    "purity": "18k",
    "weight_grams": 8.5,
    "estimated_price": 500,
    "is_published": true,
    "images": ["https://example.com/image1.jpg"]
  }'
```

### Update Product (Admin)
```bash
curl -X PUT http://localhost:8000/api/admin/products/1 \
  -H "Authorization: Bearer ADMIN_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "name": "Updated Gold Ring",
    "estimated_price": 550
  }'
```

### Delete Product (Admin)
```bash
curl -X DELETE http://localhost:8000/api/admin/products/1 \
  -H "Authorization: Bearer ADMIN_TOKEN_HERE" \
  -H "Accept: application/json"
```

---

## Testing with PowerShell (Windows)

### Register User
```powershell
$body = @{
    name = "Test User"
    email = "test@example.com"
    password = "password123"
    password_confirmation = "password123"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8000/api/register" -Method Post -Body $body -ContentType "application/json"
```

### Login
```powershell
$body = @{
    email = "test@example.com"
    password = "password123"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8000/api/login" -Method Post -Body $body -ContentType "application/json"
$token = $response.token
Write-Host "Token: $token"
```

### Get Gold Prices (Public)
```powershell
Invoke-RestMethod -Uri "http://localhost:8000/api/gold-prices/current" -Method Get
```

### Get User Info (Authenticated)
```powershell
$headers = @{
    "Authorization" = "Bearer $token"
    "Accept" = "application/json"
}
Invoke-RestMethod -Uri "http://localhost:8000/api/user" -Method Get -Headers $headers
```

---

## Quick Test Script

Save this as `test_api.ps1`:

```powershell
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
$registerBody = @{
    name = "Test User $(Get-Random)"
    email = "test$(Get-Random)@example.com"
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
}

Write-Host "`n=== Testing Complete ===" -ForegroundColor Green
```

Run with:
```powershell
.\test_api.ps1
```

