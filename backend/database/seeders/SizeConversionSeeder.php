<?php

namespace Database\Seeders;

use App\Models\SizeConversion;
use Illuminate\Database\Seeder;

class SizeConversionSeeder extends Seeder
{
    public function run(): void
    {
        // Generate standard size conversion chart
        $sizes = [];
        
        for ($usSize = 3; $usSize <= 15; $usSize += 0.5) {
            $circumferenceMm = 36.5 + ($usSize * 3.14);
            $diameterMm = $circumferenceMm / M_PI;
            $ukSize = $usSize - 0.5;
            $euSize = round($circumferenceMm / 3.14, 1);

            SizeConversion::create([
                'diameter_mm' => round($diameterMm, 2),
                'circumference_mm' => round($circumferenceMm, 2),
                'size_us' => $usSize,
                'size_uk' => round($ukSize, 1),
                'size_eu' => $euSize,
                'size_asia' => $euSize,
            ]);
        }
    }
}

