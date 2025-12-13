package com.ringsizer.app.data.remote

import com.ringsizer.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface RingSizerApi {
    
    // Authentication
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    
    @POST("logout")
    suspend fun logout(): Response<ApiResponse>
    
    @GET("user")
    suspend fun getCurrentUser(): Response<User>
    
    // Gold Prices
    @GET("gold-prices/current")
    suspend fun getCurrentGoldPrices(@Query("currency") currency: String? = null): Response<GoldPricesResponse>
    
    @GET("gold-prices/history")
    suspend fun getGoldPriceHistory(
        @Query("purity") purity: String,
        @Query("days") days: Int = 30,
        @Query("currency") currency: String = "MAD"
    ): Response<GoldPriceHistoryResponse>
    
    @POST("calculate-price")
    suspend fun calculatePrice(@Body request: PriceCalculationRequest): Response<PriceCalculationResponse>
    
    // Measurements
    @POST("measurements")
    suspend fun saveMeasurement(@Body measurement: MeasurementRequest): Response<MeasurementResponse>
    
    @GET("measurements")
    suspend fun getMeasurements(@Query("type") type: String? = null): Response<MeasurementsResponse>
    
    @GET("measurements/{id}")
    suspend fun getMeasurement(@Path("id") id: Int): Response<MeasurementResponse>
    
    @DELETE("measurements/{id}")
    suspend fun deleteMeasurement(@Path("id") id: Int): Response<ApiResponse>
    
    @GET("size-conversion")
    suspend fun getSizeConversion(): Response<SizeConversionResponse>
    
    // Products
    @GET("products")
    suspend fun getProducts(
        @Query("type") type: String? = null,
        @Query("purity") purity: String? = null,
        @Query("min_weight") minWeight: Double? = null,
        @Query("max_weight") maxWeight: Double? = null,
        @Query("min_price") minPrice: Double? = null,
        @Query("max_price") maxPrice: Double? = null
    ): Response<ProductsResponse>
    
    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): Response<ProductResponse>
    
    // Admin Products
    @GET("admin/products")
    suspend fun getAdminProducts(
        @Query("per_page") perPage: Int? = null
    ): Response<ProductsResponse>
    
    @GET("admin/products/{id}")
    suspend fun getAdminProduct(@Path("id") id: Int): Response<ProductResponse>
    
    @POST("admin/products")
    suspend fun createProduct(@Body product: CreateProductRequest): Response<ProductResponse>
    
    @PUT("admin/products/{id}")
    suspend fun updateProduct(@Path("id") id: Int, @Body product: UpdateProductRequest): Response<ProductResponse>
    
    @DELETE("admin/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): Response<ApiResponse>
}

