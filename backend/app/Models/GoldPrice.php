<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class GoldPrice extends Model
{
    use HasFactory;

    public $timestamps = false;

    protected $fillable = [
        'purity',
        'price_per_gram',
        'currency',
        'updated_at',
    ];

    protected $casts = [
        'price_per_gram' => 'decimal:2',
        'updated_at' => 'datetime',
    ];

    public static function getCurrentPrices(?string $currency = null): array
    {
        $query = self::query();
        
        if ($currency) {
            $query->where('currency', $currency);
            // Return flat array when currency is specified
            return $query->get()->map(function ($price) {
                return [
                    'purity' => $price->purity,
                    'price_per_gram' => (float) $price->price_per_gram,
                    'currency' => $price->currency,
                    'updated_at' => $price->updated_at->toIso8601String(),
                ];
            })->values()->toArray();
        }
        
        // Return grouped by currency when no currency specified
        return $query->get()
            ->groupBy('currency')
            ->map(function ($prices) {
                return $prices->map(function ($price) {
                    return [
                        'purity' => $price->purity,
                        'price_per_gram' => (float) $price->price_per_gram,
                        'currency' => $price->currency,
                        'updated_at' => $price->updated_at->toIso8601String(),
                    ];
                })->values()->toArray();
            })
            ->toArray();
    }
}

