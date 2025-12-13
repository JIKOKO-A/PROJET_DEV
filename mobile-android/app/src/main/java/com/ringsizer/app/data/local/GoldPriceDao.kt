package com.ringsizer.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoldPriceDao {
    
    @Query("SELECT * FROM gold_prices")
    fun getAllPrices(): Flow<List<GoldPriceEntity>>
    
    @Query("SELECT * FROM gold_prices WHERE purity = :purity")
    suspend fun getPriceByPurity(purity: String): GoldPriceEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrice(price: GoldPriceEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPrices(prices: List<GoldPriceEntity>)
    
    @Query("DELETE FROM gold_prices")
    suspend fun deleteAllPrices()
}

