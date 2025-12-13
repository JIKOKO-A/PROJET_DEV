<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Product;
use App\Services\GoldPriceService;
use Illuminate\Http\Request;

class ProductController extends Controller
{
    private GoldPriceService $goldPriceService;

    public function __construct(GoldPriceService $goldPriceService)
    {
        $this->goldPriceService = $goldPriceService;
    }

    public function index(Request $request)
    {
        $query = Product::where('is_published', true);

        // Filters
        if ($request->has('type')) {
            $query->where('type', $request->type);
        }

        if ($request->has('purity')) {
            $query->where('purity', $request->purity);
        }

        if ($request->has('min_weight')) {
            $query->where('weight_grams', '>=', $request->min_weight);
        }

        if ($request->has('max_weight')) {
            $query->where('weight_grams', '<=', $request->max_weight);
        }

        if ($request->has('min_price')) {
            $query->where('estimated_price', '>=', $request->min_price);
        }

        if ($request->has('max_price')) {
            $query->where('estimated_price', '<=', $request->max_price);
        }

        $products = $query->orderBy('created_at', 'desc')
            ->paginate($request->input('per_page', 15));

        // Calculate current estimated price if not set
        $products->getCollection()->transform(function ($product) {
            if (!$product->estimated_price) {
                try {
                    $calculation = $this->goldPriceService->calculateValue(
                        $product->weight_grams,
                        $product->purity
                    );
                    $product->current_estimated_price = $calculation['total_value'];
                } catch (\Exception $e) {
                    $product->current_estimated_price = null;
                }
            } else {
                $product->current_estimated_price = $product->estimated_price;
            }
            return $product;
        });

        return response()->json([
            'success' => true,
            'data' => $products,
        ]);
    }

    public function show($id)
    {
        $product = Product::where('is_published', true)->findOrFail($id);

        // Calculate current estimated price
        try {
            $calculation = $this->goldPriceService->calculateValue(
                $product->weight_grams,
                $product->purity
            );
            $product->current_estimated_price = $calculation['total_value'];
            $product->price_breakdown = $calculation;
        } catch (\Exception $e) {
            $product->current_estimated_price = $product->estimated_price;
        }

        return response()->json([
            'success' => true,
            'data' => $product,
        ]);
    }
}

