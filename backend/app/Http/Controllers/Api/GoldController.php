<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\CalculatePriceRequest;
use App\Services\GoldPriceService;
use Illuminate\Http\Request;

class GoldController extends Controller
{
    private GoldPriceService $goldPriceService;

    public function __construct(GoldPriceService $goldPriceService)
    {
        $this->goldPriceService = $goldPriceService;
    }

    public function getCurrentPrices(Request $request)
    {
        $currency = $request->query('currency') ?: $request->input('currency'); // Support both query and input
        
        $prices = $this->goldPriceService->getCurrentPrices($currency);

        // If currency is specified, return flat array. Otherwise return grouped by currency
        if ($currency) {
            // Ensure we return an array, not an object
            $priceArray = is_array($prices) ? array_values($prices) : [];
            return response()->json([
                'success' => true,
                'data' => $priceArray,
            ]);
        }

        return response()->json([
            'success' => true,
            'data' => $prices,
        ]);
    }

    public function getPriceHistory(Request $request)
    {
        $request->validate([
            'purity' => 'required|in:24k,22k,18k,14k',
            'days' => 'sometimes|integer|min:1|max:365',
            'currency' => 'sometimes|string|in:USD,EUR,MAD',
        ]);

        $purity = $request->input('purity', '24k');
        $days = $request->input('days', 30);
        $currency = $request->input('currency', 'MAD');

        $history = $this->goldPriceService->getPriceHistory($purity, $days, $currency);

        return response()->json([
            'success' => true,
            'data' => $history,
        ]);
    }

    public function calculatePrice(CalculatePriceRequest $request)
    {
        $validated = $request->validated();

        try {
            $result = $this->goldPriceService->calculateValue(
                $validated['weight_grams'],
                $validated['purity'],
                $validated['making_charges_percent'] ?? 10,
                $validated['currency'] ?? 'MAD',
                $validated['size'] ?? null
            );

            return response()->json([
                'success' => true,
                'data' => $result,
            ]);
        } catch (\Exception $e) {
            return response()->json([
                'success' => false,
                'message' => $e->getMessage(),
            ], 400);
        }
    }
}

