package com.ringsizer.app.util

object SizeCalculator {
    
    /**
     * Standard ring size lookup table matching Moon Magic's sizing system
     * Based on industry-standard conversions: US, UK, EU sizes
     */
    private data class RingSizeEntry(
        val diameterMm: Double,
        val circumferenceMm: Double,
        val sizeUs: Double,
        val sizeUk: Double,
        val sizeEu: Double
    )
    
    // Standard ring size lookup table (matching Moon Magic's system)
    private val ringSizeTable = listOf(
        RingSizeEntry(14.0, 44.0, 3.0, 2.5, 17.3),
        RingSizeEntry(14.3, 44.9, 3.3, 2.8, 17.7),
        RingSizeEntry(14.5, 45.5, 3.5, 3.0, 17.9),
        RingSizeEntry(14.7, 46.2, 3.8, 3.3, 18.2),
        RingSizeEntry(14.9, 46.8, 4.0, 3.5, 18.4),
        RingSizeEntry(15.1, 47.4, 4.3, 3.8, 18.7),
        RingSizeEntry(15.3, 48.1, 4.5, 4.0, 18.9),
        RingSizeEntry(15.5, 48.7, 4.8, 4.3, 19.2),
        RingSizeEntry(15.7, 49.3, 5.0, 4.5, 19.4),
        RingSizeEntry(15.9, 49.9, 5.3, 4.8, 19.6),
        RingSizeEntry(16.0, 50.3, 5.5, 5.0, 19.8),
        RingSizeEntry(16.1, 50.6, 5.6, 5.1, 19.9),
        RingSizeEntry(16.3, 51.2, 5.8, 5.3, 20.2),
        RingSizeEntry(16.5, 51.8, 6.0, 5.5, 20.4),
        RingSizeEntry(16.7, 52.5, 6.3, 5.8, 20.7),
        RingSizeEntry(16.9, 53.1, 6.5, 6.0, 20.9),
        RingSizeEntry(17.1, 53.7, 6.8, 6.3, 21.1),
        RingSizeEntry(17.3, 54.4, 7.0, 6.5, 21.4),
        RingSizeEntry(17.5, 55.0, 7.3, 6.8, 21.7),
        RingSizeEntry(17.7, 55.6, 7.5, 7.0, 21.9),
        RingSizeEntry(17.9, 56.2, 7.8, 7.3, 22.1),
        RingSizeEntry(18.0, 56.5, 8.0, 7.5, 22.2),
        RingSizeEntry(18.1, 56.9, 8.1, 7.6, 22.4),
        RingSizeEntry(18.3, 57.5, 8.3, 7.8, 22.6),
        RingSizeEntry(18.5, 58.1, 8.5, 8.0, 22.9),
        RingSizeEntry(18.7, 58.7, 8.8, 8.3, 23.1),
        RingSizeEntry(18.9, 59.4, 9.0, 8.5, 23.4),
        RingSizeEntry(19.1, 60.0, 9.3, 8.8, 23.6),
        RingSizeEntry(19.3, 60.6, 9.5, 9.0, 23.9),
        RingSizeEntry(19.5, 61.3, 9.8, 9.3, 24.1),
        RingSizeEntry(19.7, 61.9, 10.0, 9.5, 24.4),
        RingSizeEntry(19.9, 62.5, 10.3, 9.8, 24.6),
        RingSizeEntry(20.1, 63.1, 10.5, 10.0, 24.8),
        RingSizeEntry(20.3, 63.8, 10.8, 10.3, 25.1),
        RingSizeEntry(20.5, 64.4, 11.0, 10.5, 25.4),
        RingSizeEntry(20.7, 65.0, 11.3, 10.8, 25.6),
        RingSizeEntry(20.9, 65.7, 11.5, 11.0, 25.9),
        RingSizeEntry(21.1, 66.3, 11.8, 11.3, 26.1),
        RingSizeEntry(21.3, 66.9, 12.0, 11.5, 26.3),
        RingSizeEntry(21.5, 67.5, 12.3, 11.8, 26.6),
        RingSizeEntry(21.7, 68.2, 12.5, 12.0, 26.9),
        RingSizeEntry(21.9, 68.8, 12.8, 12.3, 27.1),
        RingSizeEntry(22.1, 69.4, 13.0, 12.5, 27.3),
        RingSizeEntry(22.3, 70.1, 13.3, 12.8, 27.6),
        RingSizeEntry(22.5, 70.7, 13.5, 13.0, 27.8),
        RingSizeEntry(22.7, 71.3, 13.8, 13.3, 28.1),
        RingSizeEntry(22.9, 71.9, 14.0, 13.5, 28.3),
        RingSizeEntry(23.1, 72.6, 14.3, 13.8, 28.6),
        RingSizeEntry(23.3, 73.2, 14.5, 14.0, 28.8),
        RingSizeEntry(23.5, 73.8, 14.8, 14.3, 29.1),
        RingSizeEntry(23.7, 74.5, 15.0, 14.5, 29.3),
        RingSizeEntry(23.9, 75.1, 15.3, 14.8, 29.6),
        RingSizeEntry(24.1, 75.7, 15.5, 15.0, 29.8),
        RingSizeEntry(24.3, 76.3, 15.8, 15.3, 30.0),
        RingSizeEntry(24.5, 77.0, 16.0, 15.5, 30.3),
        RingSizeEntry(24.7, 77.6, 16.3, 15.8, 30.6),
        RingSizeEntry(24.9, 78.2, 16.5, 16.0, 30.8),
        RingSizeEntry(25.1, 78.9, 16.8, 16.3, 31.1),
        RingSizeEntry(25.3, 79.5, 17.0, 16.5, 31.3),
        RingSizeEntry(25.5, 80.1, 17.3, 16.8, 31.5),
        RingSizeEntry(25.7, 80.7, 17.5, 17.0, 31.8),
        RingSizeEntry(25.9, 81.4, 17.8, 17.3, 32.0),
        RingSizeEntry(26.1, 82.0, 18.0, 17.5, 32.3),
        RingSizeEntry(26.3, 82.6, 18.3, 17.8, 32.5),
        RingSizeEntry(26.5, 83.2, 18.5, 18.0, 32.8),
        RingSizeEntry(26.7, 83.9, 18.8, 18.3, 33.0),
        RingSizeEntry(26.9, 84.5, 19.0, 18.5, 33.3),
        RingSizeEntry(27.1, 85.1, 19.3, 18.8, 33.5),
        RingSizeEntry(27.3, 85.8, 19.5, 19.0, 33.8),
        RingSizeEntry(27.5, 86.4, 19.8, 19.3, 34.0),
        RingSizeEntry(27.7, 87.0, 20.0, 19.5, 34.3),
        RingSizeEntry(27.9, 87.6, 20.3, 19.8, 34.5),
        RingSizeEntry(28.1, 88.3, 20.5, 20.0, 34.8),
        RingSizeEntry(28.3, 88.9, 20.8, 20.3, 35.0),
        RingSizeEntry(28.5, 89.5, 21.0, 20.5, 35.3),
        RingSizeEntry(28.7, 90.2, 21.3, 20.8, 35.5),
        RingSizeEntry(28.9, 90.8, 21.5, 21.0, 35.8),
        RingSizeEntry(29.1, 91.4, 21.8, 21.3, 36.0),
        RingSizeEntry(29.3, 92.1, 22.0, 21.5, 36.3),
        RingSizeEntry(29.5, 92.7, 22.3, 21.8, 36.5),
        RingSizeEntry(29.7, 93.3, 22.5, 22.0, 36.8),
        RingSizeEntry(29.9, 94.0, 22.8, 22.3, 37.0),
        RingSizeEntry(30.1, 94.6, 23.0, 22.5, 37.3),
        RingSizeEntry(30.3, 95.2, 23.3, 22.8, 37.5),
        RingSizeEntry(30.5, 95.9, 23.5, 23.0, 37.8),
        RingSizeEntry(30.7, 96.5, 23.8, 23.3, 38.0),
        RingSizeEntry(30.9, 97.1, 24.0, 23.5, 38.3),
        RingSizeEntry(31.1, 97.8, 24.3, 23.8, 38.5),
        RingSizeEntry(31.3, 98.4, 24.5, 24.0, 38.8),
        RingSizeEntry(31.5, 99.0, 24.8, 24.3, 39.0),
        RingSizeEntry(31.7, 99.7, 25.0, 24.5, 39.3),
        RingSizeEntry(31.9, 100.3, 25.3, 24.8, 39.5),
        RingSizeEntry(32.1, 100.9, 25.5, 25.0, 39.8),
        RingSizeEntry(32.3, 101.6, 25.8, 25.3, 40.0),
        RingSizeEntry(32.5, 102.2, 26.0, 25.5, 40.3),
        RingSizeEntry(32.7, 102.8, 26.3, 25.8, 40.5),
        RingSizeEntry(32.9, 103.5, 26.5, 26.0, 40.8),
        RingSizeEntry(33.1, 104.1, 26.8, 26.3, 41.0),
        RingSizeEntry(33.3, 104.7, 27.0, 26.5, 41.3),
        RingSizeEntry(33.5, 105.4, 27.3, 26.8, 41.5),
        RingSizeEntry(33.7, 106.0, 27.5, 27.0, 41.8),
        RingSizeEntry(33.9, 106.6, 27.8, 27.3, 42.0),
        RingSizeEntry(34.1, 107.3, 28.0, 27.5, 42.3),
        RingSizeEntry(34.3, 107.9, 28.3, 27.8, 42.5),
        RingSizeEntry(34.5, 108.5, 28.5, 28.0, 42.8),
        RingSizeEntry(34.7, 109.2, 28.8, 28.3, 43.0),
        RingSizeEntry(34.9, 109.8, 29.0, 28.5, 43.3),
        RingSizeEntry(35.1, 110.4, 29.3, 28.8, 43.5),
        RingSizeEntry(35.3, 111.1, 29.5, 29.0, 43.8),
        RingSizeEntry(35.5, 111.7, 29.8, 29.3, 44.0),
        RingSizeEntry(35.7, 112.3, 30.0, 29.5, 44.3)
    )
    
    /**
     * Convert diameter (mm) to ring size using lookup table matching Moon Magic's system
     * Finds the closest match in the standard size table
     */
    fun diameterToRingSize(diameterMm: Double): Map<String, Double> {
        val actualCircumferenceMm = diameterMm * Math.PI
        
        // Find the closest match in the lookup table
        val closestEntry = ringSizeTable.minByOrNull { 
            kotlin.math.abs(it.diameterMm - diameterMm) 
        } ?: ringSizeTable.first()
        
        // If exact match or very close, use table values
        // Otherwise interpolate between closest entries
        val sizeUs: Double
        val sizeUk: Double
        val sizeEu: Double
        
        if (kotlin.math.abs(closestEntry.diameterMm - diameterMm) < 0.1) {
            // Very close match, use table value
            sizeUs = closestEntry.sizeUs
            sizeUk = closestEntry.sizeUk
            sizeEu = closestEntry.sizeEu
        } else {
            // Interpolate between closest entries
            val index = ringSizeTable.indexOf(closestEntry)
            val prevIndex = (index - 1).coerceAtLeast(0)
            val nextIndex = (index + 1).coerceAtMost(ringSizeTable.size - 1)
            
            val prev = ringSizeTable[prevIndex]
            val next = ringSizeTable[nextIndex]
            
            val ratio = (diameterMm - prev.diameterMm) / (next.diameterMm - prev.diameterMm)
            
            sizeUs = prev.sizeUs + (next.sizeUs - prev.sizeUs) * ratio
            sizeUk = prev.sizeUk + (next.sizeUk - prev.sizeUk) * ratio
            sizeEu = prev.sizeEu + (next.sizeEu - prev.sizeEu) * ratio
        }
        
        return mapOf(
            "diameter_mm" to diameterMm,
            "circumference_mm" to actualCircumferenceMm,
            "size_us" to sizeUs.coerceIn(3.0, 30.0),
            "size_uk" to sizeUk.coerceIn(2.5, 29.5),
            "size_eu" to sizeEu.coerceIn(17.0, 44.0),
            "size_asia" to sizeEu.coerceIn(17.0, 44.0) // Asia uses same as EU
        )
    }
    
    /**
     * Convert wrist circumference (cm) to bracelet size
     */
    fun wristToBraceletSize(
        wristCircumferenceCm: Double,
        fitType: String = "comfortable"
    ): Map<String, Double> {
        // Fit adjustments
        val adjustments = mapOf(
            "snug" to 0.5,
            "comfortable" to 1.5,
            "loose" to 2.5
        )
        
        val adjustment = adjustments[fitType] ?: 1.5
        val braceletCircumferenceCm = wristCircumferenceCm + adjustment
        val braceletCircumferenceMm = braceletCircumferenceCm * 10
        
        return mapOf(
            "wrist_circumference_cm" to wristCircumferenceCm,
            "bracelet_circumference_cm" to braceletCircumferenceCm,
            "bracelet_circumference_mm" to braceletCircumferenceMm,
            "adjustment_cm" to adjustment
        )
    }
}

