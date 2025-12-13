<?php

namespace App\Services;

use App\Models\SizeConversion;

class SizeCalculationService
{
    /**
     * Convert diameter (mm) to ring size
     */
    public function diameterToRingSize(float $diameterMm): array
    {
        $circumferenceMm = $diameterMm * M_PI;

        return $this->circumferenceToRingSize($circumferenceMm, $diameterMm);
    }

    /**
     * Convert circumference (mm) to ring size
     */
    public function circumferenceToRingSize(float $circumferenceMm, ?float $diameterMm = null): array
    {
        if ($diameterMm === null) {
            $diameterMm = $circumferenceMm / M_PI;
        }

        // US Size: (circumference - 36.5) / 3.14
        $sizeUs = ($circumferenceMm - 36.5) / 3.14;
        $sizeUs = round($sizeUs, 1);

        // UK Size: US Size - 0.5 (approximate)
        $sizeUk = round($sizeUs - 0.5, 1);

        // EU Size: circumference / 3.14 (approximate)
        $sizeEu = round($circumferenceMm / 3.14, 1);

        // Asia Size: Similar to EU
        $sizeAsia = round($sizeEu, 1);

        return [
            'diameter_mm' => round($diameterMm, 2),
            'circumference_mm' => round($circumferenceMm, 2),
            'size_us' => $sizeUs,
            'size_uk' => $sizeUk,
            'size_eu' => $sizeEu,
            'size_asia' => $sizeAsia,
        ];
    }

    /**
     * Get size conversion chart
     */
    public function getSizeChart(): array
    {
        // Generate standard size chart
        $sizes = [];
        
        // Common ring sizes (US 3 to 15)
        for ($usSize = 3; $usSize <= 15; $usSize += 0.5) {
            $circumferenceMm = 36.5 + ($usSize * 3.14);
            $diameterMm = $circumferenceMm / M_PI;
            $ukSize = $usSize - 0.5;
            $euSize = round($circumferenceMm / 3.14, 1);

            $sizes[] = [
                'diameter_mm' => round($diameterMm, 2),
                'circumference_mm' => round($circumferenceMm, 2),
                'size_us' => $usSize,
                'size_uk' => round($ukSize, 1),
                'size_eu' => $euSize,
                'size_asia' => $euSize,
            ];
        }

        return $sizes;
    }

    /**
     * Convert bracelet wrist size to bracelet size
     */
    public function wristToBraceletSize(float $wristCircumferenceCm, string $fit = 'snug'): array
    {
        // Fit adjustments
        $adjustments = [
            'snug' => 0.5,      // Add 0.5cm
            'comfortable' => 1.5, // Add 1.5cm
            'loose' => 2.5,     // Add 2.5cm
        ];

        $adjustment = $adjustments[$fit] ?? 1.5;
        $braceletCircumferenceCm = $wristCircumferenceCm + $adjustment;
        $braceletCircumferenceMm = $braceletCircumferenceCm * 10;

        return [
            'wrist_circumference_cm' => round($wristCircumferenceCm, 2),
            'bracelet_circumference_cm' => round($braceletCircumferenceCm, 2),
            'bracelet_circumference_mm' => round($braceletCircumferenceMm, 2),
            'fit_type' => $fit,
            'adjustment_cm' => $adjustment,
        ];
    }
}

