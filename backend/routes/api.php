<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\GoldController;
use App\Http\Controllers\Api\MeasurementController;
use App\Http\Controllers\Api\ProductController;
use App\Http\Controllers\Api\Admin\ProductController as AdminProductController;
use Illuminate\Support\Facades\Route;

// Public routes
Route::post('/register', [AuthController::class, 'register']);
Route::post('/login', [AuthController::class, 'login']);
Route::get('/gold-prices/current', [GoldController::class, 'getCurrentPrices']);
Route::get('/size-conversion', [MeasurementController::class, 'getSizeConversion']);

// Protected routes
Route::middleware('auth:sanctum')->group(function () {
    // Authentication
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/user', [AuthController::class, 'user']);

    // Measurements
    Route::apiResource('measurements', MeasurementController::class)->except(['update']);

    // Gold prices
    Route::get('/gold-prices/history', [GoldController::class, 'getPriceHistory']);
    Route::post('/calculate-price', [GoldController::class, 'calculatePrice']);

    // Products (public view)
    Route::get('/products', [ProductController::class, 'index']);
    Route::get('/products/{id}', [ProductController::class, 'show']);

    // Admin routes
    Route::prefix('admin')->group(function () {
        Route::apiResource('products', AdminProductController::class);
    });
});

