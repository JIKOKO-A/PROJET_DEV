package com.ringsizer.app.util

/**
 * Extension functions for currency formatting
 */
object CurrencyExtensions {
    
    /**
     * Format price with currency symbol
     */
    fun formatPrice(price: Double?, currency: String?): String {
        val amount = price ?: 0.0
        val curr = currency ?: "MAD"
        
        return when (curr) {
            "USD" -> "$${String.format("%.2f", amount)}"
            "EUR" -> "€${String.format("%.2f", amount)}"
            "MAD" -> "MAD ${String.format("%.2f", amount)}"
            else -> "MAD ${String.format("%.2f", amount)}"
        }
    }
    
    /**
     * Get currency symbol
     */
    fun getCurrencySymbol(currency: String?): String {
        return when (currency) {
            "USD" -> "$"
            "EUR" -> "€"
            "MAD" -> "MAD "
            else -> "MAD "
        }
    }
    
    /**
     * Format price with label (e.g., "Price: $100.00")
     */
    fun formatPriceWithLabel(price: Double?, currency: String?, label: String = "Price"): String {
        return "$label: ${formatPrice(price, currency)}"
    }
}

