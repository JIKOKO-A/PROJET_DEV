# API Endpoints Documentation

## Public Endpoints (No Authentication Required)

### Gold Prices
- `GET /api/gold-prices/current?currency={USD|EUR|MAD}` - Get current gold prices

### Size Conversion
- `GET /api/size-conversion` - Get size conversion tables

### Authentication
- `POST /api/register` - Register new user
- `POST /api/login` - Login user

---

## Protected Endpoints (Authentication Required)

### Authentication
- `POST /api/logout` - Logout user
- `GET /api/user` - Get current user info

### Measurements
- `GET /api/measurements` - Get user measurements
- `POST /api/measurements` - Create measurement
- `DELETE /api/measurements/{id}` - Delete measurement

### Gold Prices
- `GET /api/gold-prices/history?purity={24k|22k|18k|14k}&days={1-365}&currency={USD|EUR|MAD}` - Get price history
- `POST /api/calculate-price` - Calculate gold value
  ```json
  {
    "weight_grams": 10.5,
    "purity": "24k",
    "making_charges_percent": 10,
    "currency": "USD"
  }
  ```

### Products (Public View - Only Published)
- `GET /api/products` - List published products
  - Query params: `type`, `purity`, `min_weight`, `max_weight`, `min_price`, `max_price`, `per_page`
- `GET /api/products/{id}` - Get product details (includes all fields: size, owner_phone, condition, owner_city)

---

## Admin Endpoints (Admin Authentication Required)

### Products Management
- `GET /api/admin/products` - List all products (admin only)
- `GET /api/admin/products/{id}` - Get product details (admin only)
- `POST /api/admin/products` - Create product
  ```json
  {
    "name": "Product Name",
    "description": "Description",
    "type": "ring|bracelet|necklace|earring|other",
    "purity": "24k|22k|18k|14k",
    "weight_grams": 10.5,
    "size": "7",
    "images": ["data:image/jpeg;base64,...", "http://..."],
    "estimated_price": 1000.00,
    "currency": "USD|EUR|MAD",
    "owner_phone": "+212612345678",
    "condition": "new|used|excellent|good|fair",
    "owner_city": "Casablanca",
    "is_published": true
  }
  ```
- `PUT /api/admin/products/{id}` - Update product (same fields as create, all optional)
- `DELETE /api/admin/products/{id}` - Delete product

---

## New Fields Added

### Product Fields
- `size` (string, nullable) - Product size
- `owner_phone` (string, nullable) - Owner's phone number
- `condition` (enum: new|used|excellent|good|fair, default: new) - Product condition
- `owner_city` (string, nullable) - Owner's city

All fields are returned in product responses and can be used in filters/queries.

