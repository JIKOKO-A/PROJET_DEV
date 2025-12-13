package com.ringsizer.app.data.repository

import com.ringsizer.app.data.local.AppDatabase
import com.ringsizer.app.data.local.GoldPriceEntity
import com.ringsizer.app.data.model.GoldPrice
import com.ringsizer.app.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class GoldPriceRepository(
    private val apiService: ApiService,
    private val database: AppDatabase
) {
    
    suspend fun getCurrentPrices(currency: String? = null): Result<List<GoldPrice>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.api.getCurrentGoldPrices(currency)
                if (response.isSuccessful && response.body() != null) {
                    val responseData = response.body()!!.data
                    
                    // Parse the response data which can be List<GoldPrice> or Map<String, List<GoldPrice>>
                    val prices: List<GoldPrice> = when (responseData) {
                        is List<*> -> {
                            responseData.filterIsInstance<GoldPrice>()
                        }
                        is Map<*, *> -> {
                            // If grouped by currency, flatten all prices or get specific currency
                            @Suppress("UNCHECKED_CAST")
                            val pricesMap = responseData as Map<String, List<GoldPrice>>
                            if (currency != null) {
                                pricesMap[currency] ?: emptyList()
                            } else {
                                pricesMap.values.flatten()
                            }
                        }
                        else -> emptyList()
                    }
                    
                    // Cache prices locally
                    val entities = prices.map { price ->
                        GoldPriceEntity(
                            purity = price.purity,
                            pricePerGram = price.pricePerGram,
                            currency = price.currency,
                            updatedAt = price.updatedAt
                        )
                    }
                    database.goldPriceDao().insertAllPrices(entities)
                    
                    Result.success(prices)
                } else {
                    // Try to get cached prices - need to get first value from Flow
                    val cachedFlow = database.goldPriceDao().getAllPrices()
                    val cachedEntities = cachedFlow.first()
                    val cachedPrices = cachedEntities.map { entity ->
                        GoldPrice(
                            id = null,
                            purity = entity.purity,
                            pricePerGram = entity.pricePerGram,
                            currency = entity.currency,
                            updatedAt = entity.updatedAt
                        )
                    }
                    if (cachedPrices.isNotEmpty()) {
                        val filteredPrices = if (currency != null) {
                            cachedPrices.filter { it.currency == currency }
                        } else {
                            cachedPrices
                        }
                        Result.success(filteredPrices)
                    } else {
                        Result.failure(Exception("Failed to fetch gold prices"))
                    }
                }
            } catch (e: Exception) {
                // Try cached prices on error - need to get first value from Flow
                try {
                    val cachedFlow = database.goldPriceDao().getAllPrices()
                    val cachedEntities = cachedFlow.first()
                    val cachedPrices = cachedEntities.map { entity ->
                        GoldPrice(
                            id = null,
                            purity = entity.purity,
                            pricePerGram = entity.pricePerGram,
                            currency = entity.currency,
                            updatedAt = entity.updatedAt
                        )
                    }
                    if (cachedPrices.isNotEmpty()) {
                        val filteredPrices = if (currency != null) {
                            cachedPrices.filter { it.currency == currency }
                        } else {
                            cachedPrices
                        }
                        Result.success(filteredPrices)
                    } else {
                        Result.failure(e)
                    }
                } catch (cacheError: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
    
    fun getCachedPrices(currency: String? = null): Flow<List<GoldPrice>> {
        return database.goldPriceDao().getAllPrices().map { entities ->
            val prices = entities.map { entity ->
                GoldPrice(
                    id = null,
                    purity = entity.purity,
                    pricePerGram = entity.pricePerGram,
                    currency = entity.currency,
                    updatedAt = entity.updatedAt
                )
            }
            if (currency != null) {
                prices.filter { it.currency == currency }
            } else {
                prices
            }
        }
    }
}

