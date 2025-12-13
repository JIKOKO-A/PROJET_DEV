package com.ringsizer.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gold_prices", primaryKeys = ["purity", "currency"])
data class GoldPriceEntity(
    val purity: String,
    val pricePerGram: Double,
    val currency: String = "MAD",
    val updatedAt: String
)

