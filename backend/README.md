# Ring Sizer Application - Laravel Backend

## Setup Instructions

1. Install dependencies:
```bash
composer install
```

2. Copy environment file:
```bash
cp .env.example .env
```

3. Generate application key:
```bash
php artisan key:generate
```

4. Configure database in `.env`:
```
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3306
DB_DATABASE=ring_sizer
DB_USERNAME=root
DB_PASSWORD=
```

5. Run migrations:
```bash
php artisan migrate
```

6. Install Sanctum:
```bash
php artisan vendor:publish --provider="Laravel\Sanctum\SanctumServiceProvider"
php artisan migrate
```

7. Configure Sanctum in `config/sanctum.php` (already configured)

8. Set up gold price API key in `.env`:
```
GOLDAPI_KEY=your_goldapi_key_here
```

9. Run the scheduler (add to crontab):
```
* * * * * cd /path-to-project && php artisan schedule:run >> /dev/null 2>&1
```

10. Start development server:
```bash
php artisan serve
```

## API Endpoints

### Authentication
- `POST /api/register` - Register new user
- `POST /api/login` - Login user
- `POST /api/logout` - Logout user
- `GET /api/user` - Get authenticated user

### Gold Prices
- `GET /api/gold-prices/current` - Get current gold prices
- `GET /api/gold-prices/history` - Get price history
- `POST /api/calculate-price` - Calculate gold value

### Measurements
- `POST /api/measurements` - Save measurement
- `GET /api/measurements` - Get user measurements
- `GET /api/size-conversion` - Get size conversion chart

### Products (Public)
- `GET /api/products` - List products (with filters)
- `GET /api/products/{id}` - Get product details

### Products (Admin)
- `POST /api/admin/products` - Create product
- `PUT /api/admin/products/{id}` - Update product
- `DELETE /api/admin/products/{id}` - Delete product

## Scheduled Jobs

Gold prices are updated every 15 minutes via scheduled job.

