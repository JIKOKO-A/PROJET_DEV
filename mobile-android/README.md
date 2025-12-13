# Ring Sizer - Native Android Kotlin App

Native Android application built with Kotlin for calculating ring/bracelet sizes and tracking gold prices.

## Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Networking**: Retrofit + OkHttp
- **Database**: Room (for offline storage)
- **Async**: Kotlin Coroutines + Flow
- **UI**: Material Design Components
- **Dependency Injection**: Manual (can be upgraded to Hilt/Dagger)

## Project Structure

```
app/src/main/java/com/ringsizer/app/
├── data/
│   ├── local/          # Room database entities and DAOs
│   ├── model/          # Data models
│   ├── remote/          # API service and Retrofit interfaces
│   └── repository/      # Repository pattern implementation
├── ui/
│   ├── auth/           # Login/Register screens
│   ├── main/           # Main dashboard
│   ├── ring/           # Ring calculator
│   ├── bracelet/       # Bracelet calculator
│   ├── gold/           # Gold price tracker and calculator
│   ├── products/       # Product catalog
│   └── profile/        # User profile and measurement history
└── util/               # Utility classes (PreferenceManager, etc.)
```

## Setup Instructions

### 1. Open in Android Studio

1. Open **Android Studio**
2. **File** → **Open**
3. Select the `mobile-android` folder
4. Wait for Gradle sync to complete

### 2. Configure API URL

The API base URL is configured in `app/build.gradle.kts`:
```kotlin
buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8000/api\"")
```

- **Android Emulator**: `http://10.0.2.2:8000/api` (already set)
- **Physical Device**: Change to your computer's IP (e.g., `http://192.168.1.100:8000/api`)

### 3. Build and Run

1. Connect an Android device or start an emulator
2. Click **Run** button (green play icon)
3. Or use: `./gradlew installDebug`

## Features

- ✅ User Authentication (Login/Register)
- ✅ Ring Size Calculator with interactive circle overlay
- ✅ Bracelet Size Calculator
- ✅ Gold Price Tracker with real-time updates
- ✅ Gold Value Calculator
- ✅ Product Catalog (view-only)
- ✅ Measurement History
- ✅ Offline Storage with Room Database

## API Integration

The app connects to the Laravel backend API. Make sure:
1. Backend server is running: `php artisan serve`
2. API URL is correctly configured
3. Network permissions are granted

## Building for Release

```bash
./gradlew assembleRelease
```

The APK will be in: `app/build/outputs/apk/release/`

## Dependencies

- **Retrofit**: HTTP client for API calls
- **Room**: Local database for offline storage
- **Coroutines**: Asynchronous programming
- **Material Components**: Modern UI components
- **Glide**: Image loading
- **MPAndroidChart**: Charts for gold price history

## Notes

- Minimum SDK: 24 (Android 7.0)
- Target SDK: 34 (Android 14)
- Java/Kotlin: JVM Target 17

