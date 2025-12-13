package com.ringsizer.app.util

object PriceCalculator {
    
    /**
     * Get purity percentage from purity string
     */
    fun getPurityPercentage(purity: String): Double {
        return when (purity) {
            "24k" -> 100.0
            "22k" -> 91.67
            "18k" -> 75.0
            "14k" -> 58.33
            else -> 100.0
        }
    }
    
    /**
     * Calculate gold value
     */
    fun calculateGoldValue(
        weightGrams: Double,
        pricePerGram: Double,
        purityPercentage: Double,
        makingChargesPercent: Double = 10.0
    ): Map<String, Double> {
        val pureGoldValue = weightGrams * pricePerGram
        val actualGoldValue = pureGoldValue * (purityPercentage / 100)
        val makingCharges = actualGoldValue * (makingChargesPercent / 100)
        val totalValue = actualGoldValue + makingCharges
        
        return mapOf(
            "weight_grams" to weightGrams,
            "price_per_gram" to pricePerGram,
            "purity_percentage" to purityPercentage,
            "pure_gold_value" to pureGoldValue,
            "actual_gold_value" to actualGoldValue,
            "making_charges_percent" to makingChargesPercent,
            "making_charges" to makingCharges,
            "total_value" to totalValue
        )
    }
}

