package com.ringsizer.app.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

// Authentication Models
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val message: String? = null,
    val user: User? = null,
    val token: String? = null
)

data class ApiResponse(
    val success: Boolean,
    val message: String?
)

// User Model
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String
)

// Gold Price Models
data class GoldPrice(
    val id: Int? = null,
    val purity: String,
    @SerializedName("price_per_gram") val pricePerGram: Double,
    val currency: String = "MAD",
    @SerializedName("updated_at") val updatedAt: String
)

data class GoldPricesResponse(
    val success: Boolean,
    val data: Any // Can be List<GoldPrice> or Map<String, List<GoldPrice>>
)

data class GoldPriceHistoryItem(
    val date: String,
    val price: Double,
    val currency: String? = null
)

data class GoldPriceHistoryResponse(
    val success: Boolean,
    val data: List<GoldPriceHistoryItem>
)

data class PriceCalculationRequest(
    @SerializedName("weight_grams") val weightGrams: Double,
    val purity: String,
    @SerializedName("making_charges_percent") val makingChargesPercent: Double = 10.0,
    val currency: String = "MAD",
    val size: Double? = null
)

data class PriceCalculationResponse(
    val success: Boolean,
    val data: PriceCalculationData
)

data class PriceCalculationData(
    @SerializedName("weight_grams") val weightGrams: Double,
    val purity: String,
    @SerializedName("price_per_gram") val pricePerGram: Double,
    @SerializedName("pure_gold_value") val pureGoldValue: Double,
    @SerializedName("making_charges_percent") val makingChargesPercent: Double,
    @SerializedName("making_charges") val makingCharges: Double,
    @SerializedName("total_value") val totalValue: Double,
    val currency: String,
    val size: Double? = null,
    @SerializedName("size_multiplier") val sizeMultiplier: Double? = null,
    @SerializedName("adjusted_gold_value") val adjustedGoldValue: Double? = null
)

// Measurement Models
data class MeasurementRequest(
    val type: String,
    @SerializedName("diameter_mm") val diameterMm: Double? = null,
    @SerializedName("circumference_mm") val circumferenceMm: Double? = null,
    @SerializedName("wrist_circumference_cm") val wristCircumferenceCm: Double? = null,
    @SerializedName("fit_type") val fitType: String? = null,
    val notes: String? = null
)

data class Measurement(
    val id: Int,
    @SerializedName("user_id") val userId: Int? = null,
    val type: String,
    val size: Double,
    val unit: String,
    @SerializedName("diameter_mm") val diameterMm: Double? = null,
    @SerializedName("circumference_mm") val circumferenceMm: Double? = null,
    @SerializedName("converted_sizes") val convertedSizes: Map<String, Any>? = null,
    val notes: String? = null,
    @SerializedName("created_at") val createdAt: String
)

data class MeasurementResponse(
    val success: Boolean,
    val data: Measurement
)

data class MeasurementsResponse(
    val success: Boolean,
    val data: List<Measurement>
)

data class SizeConversionItem(
    @SerializedName("diameter_mm") val diameterMm: Double,
    @SerializedName("circumference_mm") val circumferenceMm: Double,
    @SerializedName("size_us") val sizeUs: Double,
    @SerializedName("size_uk") val sizeUk: Double,
    @SerializedName("size_eu") val sizeEu: Double,
    @SerializedName("size_asia") val sizeAsia: Double
)

data class SizeConversionResponse(
    val success: Boolean,
    val data: List<SizeConversionItem>
)

// Product Models
@Parcelize
data class Product(
    val id: Int,
    val name: String,
    val description: String? = null,
    val type: String,
    val purity: String,
    @SerializedName("weight_grams") val weightGrams: Double,
    val size: String? = null,
    val images: List<String>? = null,
    @SerializedName("estimated_price") val estimatedPrice: Double? = null,
    @SerializedName("current_estimated_price") val currentEstimatedPrice: Double? = null,
    val currency: String? = "MAD",
    @SerializedName("owner_phone") val ownerPhone: String? = null,
    val condition: String? = "new",
    @SerializedName("owner_city") val ownerCity: String? = null,
    @SerializedName("is_published") val isPublished: Boolean,
    @SerializedName("created_at") val createdAt: String
) : Parcelable

data class ProductResponse(
    val success: Boolean,
    val data: Product
)

data class ProductsResponse(
    val success: Boolean,
    val data: ProductsData
)

data class ProductsData(
    val data: List<Product> = emptyList(),
    @SerializedName("current_page") val currentPage: Int = 1,
    val total: Int = 0,
    @SerializedName("per_page") val perPage: Int? = null,
    @SerializedName("last_page") val lastPage: Int? = null
)

// Admin Product Models
data class CreateProductRequest(
    val name: String,
    val description: String? = null,
    val type: String,
    val purity: String,
    @SerializedName("weight_grams") val weightGrams: Double,
    val size: String? = null,
    val images: List<String>? = null,
    @SerializedName("estimated_price") val estimatedPrice: Double? = null,
    val currency: String? = "MAD",
    @SerializedName("owner_phone") val ownerPhone: String? = null,
    val condition: String? = "new",
    @SerializedName("owner_city") val ownerCity: String? = null,
    @SerializedName("is_published") val isPublished: Boolean = false
)

data class UpdateProductRequest(
    val name: String? = null,
    val description: String? = null,
    val type: String? = null,
    val purity: String? = null,
    @SerializedName("weight_grams") val weightGrams: Double? = null,
    val size: String? = null,
    val images: List<String>? = null,
    @SerializedName("estimated_price") val estimatedPrice: Double? = null,
    val currency: String? = null,
    @SerializedName("owner_phone") val ownerPhone: String? = null,
    val condition: String? = null,
    @SerializedName("owner_city") val ownerCity: String? = null,
    @SerializedName("is_published") val isPublished: Boolean? = null
)

