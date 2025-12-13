<?php

namespace App\Services;

use App\Models\GoldPrice;
use App\Models\GoldPriceHistory;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Log;

class GoldPriceService
{
    private string $apiKey;
    private string $baseUrl;

    public function __construct()
    {
        $this->apiKey = config('services.goldapi.key', env('GOLDAPI_KEY'));
        $this->baseUrl = config('services.goldapi.base_url', env('GOLDAPI_BASE_URL', 'https://www.goldapi.io/api'));
    }

    /**
     * Update gold prices from external API for multiple currencies
     */
    public function updatePrices(?string $currency = null): bool
    {
        try {
            // Supported currencies
            $currencies = $currency ? [$currency] : ['MAD', 'USD', 'EUR'];
            
            // Calculate prices for different purities
            $purities = [
                '24k' => 1.0,      // 100% gold
                '22k' => 0.9167,   // 91.67% gold
                '18k' => 0.75,     // 75% gold
                '14k' => 0.5833,   // 58.33% gold
            ];

            $now = now();
            $successCount = 0;

            foreach ($currencies as $curr) {
                try {
                    $price24k = null;
                    
                    // Check if currency needs conversion (like MAD)
                    if ($curr === 'MAD') {
                        // Fetch USD price first, then convert to MAD
                        $usdResponse = Http::withHeaders([
                            'x-access-token' => $this->apiKey,
                        ])->get("{$this->baseUrl}/XAU/USD");
                        
                        if ($usdResponse->successful()) {
                            $usdData = $usdResponse->json();
                            $usdPrice24k = $usdData['price_gram_24k'] ?? null;
                            
                            if ($usdPrice24k) {
                                // Get USD to MAD exchange rate (approximate, update as needed)
                                // You can use an exchange rate API here
                                $usdToMadRate = $this->getExchangeRate('USD', 'MAD');
                                $price24k = $usdPrice24k * $usdToMadRate;
                            }
                        }
                    } else {
                        // Fetch 24k gold price for this currency directly
                        $response = Http::withHeaders([
                            'x-access-token' => $this->apiKey,
                        ])->get("{$this->baseUrl}/XAU/{$curr}");

                        if (!$response->successful()) {
                            Log::warning("Gold API request failed for {$curr}", [
                                'status' => $response->status(),
                                'body' => $response->body(),
                            ]);
                            continue;
                        }

                        $data = $response->json();
                        $price24k = $data['price_gram_24k'] ?? null;
                    }

                    if (!$price24k) {
                        Log::warning("Invalid gold API response for {$curr}");
                        continue;
                    }

                    // Update prices for all purities in this currency
                    foreach ($purities as $purity => $percentage) {
                        $pricePerGram = $price24k * $percentage;

                        GoldPrice::updateOrCreate(
                            [
                                'purity' => $purity,
                                'currency' => $curr,
                            ],
                            [
                                'price_per_gram' => round($pricePerGram, 2),
                                'updated_at' => $now,
                            ]
                        );

                        // Store in history (once per day)
                        GoldPriceHistory::firstOrCreate(
                            [
                                'purity' => $purity,
                                'currency' => $curr,
                                'date_recorded' => $now->toDateString(),
                            ],
                            [
                                'price' => round($pricePerGram, 2),
                            ]
                        );
                    }

                    $successCount++;
                } catch (\Exception $e) {
                    Log::error("Error updating gold prices for {$curr}", [
                        'message' => $e->getMessage(),
                    ]);
                    continue;
                }
            }

            return $successCount > 0;
        } catch (\Exception $e) {
            Log::error('Error updating gold prices', [
                'message' => $e->getMessage(),
                'trace' => $e->getTraceAsString(),
            ]);
            return false;
        }
    }

    /**
     * Get exchange rate between two currencies
     * For currencies not directly supported by GoldAPI, use conversion rates
     */
    private function getExchangeRate(string $from, string $to): float
    {
        // Hardcoded exchange rates (update these or use an exchange rate API)
        $rates = [
            'USD_MAD' => 10.0,  // 1 USD = 10 MAD (approximate, update regularly)
            'EUR_MAD' => 11.0,  // 1 EUR = 11 MAD (approximate, update regularly)
            'USD_EUR' => 0.85,  // 1 USD = 0.85 EUR (approximate)
        ];
        
        $key = "{$from}_{$to}";
        if (isset($rates[$key])) {
            return $rates[$key];
        }
        
        // If reverse rate exists, return inverse
        $reverseKey = "{$to}_{$from}";
        if (isset($rates[$reverseKey])) {
            return 1 / $rates[$reverseKey];
        }
        
        // Default to 1 if no rate found
        Log::warning("Exchange rate not found for {$from} to {$to}, using 1.0");
        return 1.0;
    }

    /**
     * Get current gold prices
     */
    public function getCurrentPrices(?string $currency = null): array
    {
        return GoldPrice::getCurrentPrices($currency);
    }

    /**
     * Get price history for a specific purity and currency
     */
    public function getPriceHistory(string $purity, int $days = 30, ?string $currency = 'MAD'): array
    {
        $startDate = now()->subDays($days)->toDateString();

        return GoldPriceHistory::where('purity', $purity)
            ->where('currency', $currency)
            ->where('date_recorded', '>=', $startDate)
            ->orderBy('date_recorded', 'asc')
            ->get()
            ->map(function ($record) {
                return [
                    'date' => $record->date_recorded->toDateString(),
                    'price' => (float) $record->price,
                    'currency' => $record->currency,
                ];
            })
            ->toArray();
    }

    /**
     * Calculate gold value
     * Size affects the price: larger sizes require more material and complexity
     * Base size is 7 (average ring size), each size up/down adds/subtracts 2% to the price
     */
    public function calculateValue(float $weightGrams, string $purity, float $makingChargesPercent = 10, string $currency = 'MAD', ?float $size = null): array
    {
        $goldPrice = GoldPrice::where('purity', $purity)
            ->where('currency', $currency)
            ->first();

        if (!$goldPrice) {
            throw new \Exception("Gold price not found for purity: {$purity} and currency: {$currency}");
        }

        $pricePerGram = (float) $goldPrice->price_per_gram;
        $pureGoldValue = $weightGrams * $pricePerGram;
        
        // Calculate size multiplier if size is provided
        $sizeMultiplier = 1.0;
        if ($size !== null && $size > 0) {
            // Base size is 7 (average ring size)
            // Each size difference adds/subtracts 2% to the price
            $baseSize = 7.0;
            $sizeFactor = 0.02; // 2% per size
            $sizeDifference = $size - $baseSize;
            $sizeMultiplier = 1.0 + ($sizeDifference * $sizeFactor);
            // Ensure multiplier is reasonable (between 0.5 and 2.0)
            $sizeMultiplier = max(0.5, min(2.0, $sizeMultiplier));
        }
        
        // Apply size multiplier to pure gold value
        $adjustedGoldValue = $pureGoldValue * $sizeMultiplier;
        $makingCharges = $adjustedGoldValue * ($makingChargesPercent / 100);
        $totalValue = $adjustedGoldValue + $makingCharges;

        $result = [
            'weight_grams' => $weightGrams,
            'purity' => $purity,
            'price_per_gram' => $pricePerGram,
            'pure_gold_value' => round($pureGoldValue, 2),
            'making_charges_percent' => $makingChargesPercent,
            'making_charges' => round($makingCharges, 2),
            'total_value' => round($totalValue, 2),
            'currency' => $currency,
        ];
        
        // Add size information if provided
        if ($size !== null && $size > 0) {
            $result['size'] = $size;
            $result['size_multiplier'] = round($sizeMultiplier, 4);
            $result['adjusted_gold_value'] = round($adjustedGoldValue, 2);
        }
        
        return $result;
    }
}

