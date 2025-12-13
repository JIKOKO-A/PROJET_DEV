# Multi-Currency API Documentation

## Supported Currencies
- **USD** (US Dollar)
- **EUR** (Euro)
- **MAD** (Moroccan Dirham) - Converted from USD

## API Endpoints

### 1. Get Current Gold Prices

#### Get all currencies
```bash
GET /api/gold-prices/current
```

**Response:**
```json
{
    "success": true,
    "data": {
        "USD": [
            {
                "purity": "24k",
                "price_per_gram": 138.23,
                "currency": "USD",
                "updated_at": "2025-12-13T11:31:33+00:00"
            },
            ...
        ],
        "EUR": [...],
        "MAD": [...]
    }
}
```

#### Get specific currency
```bash
GET /api/gold-prices/current?currency=USD
GET /api/gold-prices/current?currency=EUR
GET /api/gold-prices/current?currency=MAD
```

**Response:**
```json
{
    "success": true,
    "data": [
        {
            "purity": "24k",
            "price_per_gram": 138.23,
            "currency": "USD",
            "updated_at": "2025-12-13T11:31:33+00:00"
        },
        ...
    ]
}
```

### 2. Get Price History

```bash
GET /api/gold-prices/history?purity=18k&days=30&currency=USD
```

**Parameters:**
- `purity` (required): 24k, 22k, 18k, or 14k
- `days` (optional): Number of days (default: 30, max: 365)
- `currency` (optional): USD, EUR, or MAD (default: USD)

### 3. Calculate Gold Price

```bash
POST /api/calculate-price
Authorization: Bearer {token}
Content-Type: application/json

{
    "weight_grams": 10.5,
    "purity": "18k",
    "making_charges_percent": 15,
    "currency": "USD"  // Optional: USD, EUR, or MAD (default: USD)
}
```

**Response:**
```json
{
    "success": true,
    "data": {
        "weight_grams": 10.5,
        "purity": "18k",
        "price_per_gram": 103.67,
        "pure_gold_value": 1088.54,
        "making_charges_percent": 15,
        "making_charges": 163.28,
        "total_value": 1251.82,
        "currency": "USD"
    }
}
```

## Updating Prices

### Update all currencies
```bash
php artisan gold:update
```

### Update specific currency
```bash
php artisan gold:update --currency=USD
php artisan gold:update --currency=EUR
php artisan gold:update --currency=MAD
```

## Currency Conversion

- **USD** and **EUR**: Fetched directly from GoldAPI.io
- **MAD**: Converted from USD using exchange rate (currently 1 USD = 10 MAD)

**Note:** The MAD exchange rate is hardcoded. To update it:
1. Edit `backend/app/Services/GoldPriceService.php`
2. Update the `getExchangeRate()` method with current rates
3. Or integrate with an exchange rate API

## Examples

### PowerShell Examples

```powershell
# Get all currencies
Invoke-RestMethod -Uri "http://localhost:8000/api/gold-prices/current" -Method Get

# Get USD only
Invoke-RestMethod -Uri "http://localhost:8000/api/gold-prices/current?currency=USD" -Method Get

# Get EUR only
Invoke-RestMethod -Uri "http://localhost:8000/api/gold-prices/current?currency=EUR" -Method Get

# Get MAD only
Invoke-RestMethod -Uri "http://localhost:8000/api/gold-prices/current?currency=MAD" -Method Get

# Calculate price in USD
$token = "your_token_here"
$headers = @{
    "Authorization" = "Bearer $token"
    "Accept" = "application/json"
}
$body = @{
    weight_grams = 10.5
    purity = "18k"
    currency = "USD"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8000/api/calculate-price" `
    -Method Post -Body $body -ContentType "application/json" -Headers $headers

# Calculate price in MAD
$body = @{
    weight_grams = 10.5
    purity = "18k"
    currency = "MAD"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8000/api/calculate-price" `
    -Method Post -Body $body -ContentType "application/json" -Headers $headers
```

## Adding More Currencies

To add more currencies:

1. Update the `updatePrices()` method in `GoldPriceService.php`:
   ```php
   $currencies = $currency ? [$currency] : ['USD', 'EUR', 'MAD', 'GBP', 'CAD'];
   ```

2. Add exchange rate in `getExchangeRate()` method if needed

3. Update validation rules in controllers to include new currency codes

4. Run: `php artisan gold:update`

