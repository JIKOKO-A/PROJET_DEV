# Ring Sizer Application

A complete mobile application for calculating ring/bracelet sizes, tracking gold prices, and managing a marketplace for gold jewelry.

## Project Structure

```
dev_mob_v2/
├── backend/          # Laravel API backend
│   ├── app/          # Application code
│   ├── database/     # Migrations and seeders
│   ├── routes/       # API routes
│   └── ...
└── mobile-android/   # Native Android Kotlin app
    ├── app/          # Application code
    └── ...
```

## Quick Start

### Backend Setup

1. Navigate to backend directory:
   ```bash
   cd backend
   ```

2. Install dependencies:
   ```bash
   composer install
   ```

3. Configure environment:
   ```bash
   cp .env.example .env
   php artisan key:generate
   ```

4. Set up database in `.env`:
   ```
   DB_CONNECTION=mysql
   DB_HOST=127.0.0.1
   DB_PORT=3306
   DB_DATABASE=ring_sizer
   DB_USERNAME=root
   DB_PASSWORD=your_password
   ```

5. Run migrations:
   ```bash
   php artisan migrate
   php artisan db:seed
   ```

6. Start server:
   ```bash
   php artisan serve
   ```

Server will run at: `http://localhost:8000`

### Frontend Setup

1. Open `mobile-android` folder in Android Studio
2. Wait for Gradle sync to complete
3. Configure API URL in `app/build.gradle.kts` if needed:
   - Emulator: `http://10.0.2.2:8000/api` (default)
   - Physical device: Your computer's IP (e.g., `http://192.168.1.100:8000/api`)
4. Run the app on an Android device or emulator

## Features

### User Features
- ✅ User Authentication (Register/Login/Logout)
- ✅ Ring Size Calculator (interactive circle with Moon Magic sizing)
- ✅ Bracelet Size Calculator
- ✅ Gold Price Tracker (real-time prices in MAD, USD, EUR)
- ✅ Gold Value Calculator (with making charges)
- ✅ Product Catalog (browse published products)
- ✅ Product Details (full information with image gallery)
- ✅ Measurement History (save and view measurements)
- ✅ Multi-Currency Support (MAD default, USD/EUR available)

### Admin Features
- ✅ Admin Dashboard
- ✅ Product Management (Create, Read, Update, Delete)
- ✅ Product Image Upload
- ✅ Currency Selection for Products
- ✅ Product Publishing Control

## Key Highlights

- **Ring Sizing**: Uses Moon Magic's ring sizing system (US sizes 3-30)
- **Multi-Currency**: Supports MAD (default), USD, and EUR
- **Marketplace**: Admin can post products with owner contact information
- **Image Gallery**: ViewPager2 with dot indicators for product images
- **Optimized Code**: Utility extensions, no code duplication
- **Modern UI**: Material Design with improved spacing and colors

## Tech Stack

### Backend
- Laravel 10+
- MySQL
- Laravel Sanctum (Authentication)
- GoldAPI.io (Gold prices)

### Frontend
- Kotlin
- Android Jetpack (ViewModel, LiveData, Navigation)
- Retrofit (API calls)
- Room (Local database)
- Coroutines (Async operations)
- Material Design

## Documentation

- Backend API: See `backend/README.md`
- Android App: See `mobile-android/README.md`

## License

Private project - All rights reserved

