<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Product;
use App\Services\GoldPriceService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;
use Illuminate\Support\Str;

class ProductController extends Controller
{
    private GoldPriceService $goldPriceService;

    public function __construct(GoldPriceService $goldPriceService)
    {
        $this->goldPriceService = $goldPriceService;
        $this->middleware('auth:sanctum');
    }

    public function index(Request $request)
    {
        $user = $request->user();
        if (!$user || !$user->isAdmin()) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthorized. Admin access required.',
            ], 403);
        }

        $products = Product::orderBy('created_at', 'desc')
            ->paginate($request->input('per_page', 15));

        return response()->json([
            'success' => true,
            'data' => $products,
        ]);
    }

    public function store(Request $request)
    {
        $user = $request->user();
        if (!$user || !$user->isAdmin()) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthorized. Admin access required.',
            ], 403);
        }

        $request->validate([
            'name' => 'required|string|max:255',
            'description' => 'sometimes|string|max:2000|nullable',
            'type' => 'required|in:ring,bracelet,necklace,earring,other',
            'purity' => 'required|in:24k,22k,18k,14k',
            'weight_grams' => 'required|numeric|min:0.01|max:999999.99',
            'size' => 'sometimes|string|max:50|nullable',
            'images' => 'sometimes|array|nullable',
            'images.*' => 'nullable|string',
            'estimated_price' => 'sometimes|nullable|numeric|min:0|max:99999999.99',
            'currency' => 'sometimes|string|in:USD,EUR,MAD|default:MAD',
            'owner_phone' => 'sometimes|string|max:20|nullable',
            'condition' => 'sometimes|string|in:new,used,excellent,good,fair|default:new',
            'owner_city' => 'sometimes|string|max:100|nullable',
            'is_published' => 'sometimes|boolean',
        ]);
        
        // Process images - convert base64 data URIs to URLs if needed
        $processedImages = $this->processImages($request->images ?? []);

        $product = Product::create([
            'admin_id' => $user->id,
            'name' => $request->name,
            'description' => $request->description,
            'type' => $request->type,
            'purity' => $request->purity,
            'weight_grams' => (float) $request->weight_grams,
            'size' => $request->input('size'),
            'images' => $processedImages,
            'estimated_price' => $request->has('estimated_price') && $request->estimated_price !== null 
                ? (float) $request->estimated_price 
                : null,
            'currency' => $request->input('currency', 'MAD'),
            'owner_phone' => $request->input('owner_phone'),
            'condition' => $request->input('condition', 'new'),
            'owner_city' => $request->input('owner_city'),
            'is_published' => $request->input('is_published', false),
        ]);

        return response()->json([
            'success' => true,
            'data' => $product,
        ], 201);
    }

    public function show($id)
    {
        $user = request()->user();
        if (!$user || !$user->isAdmin()) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthorized. Admin access required.',
            ], 403);
        }

        $product = Product::findOrFail($id);

        return response()->json([
            'success' => true,
            'data' => $product,
        ]);
    }

    public function update(Request $request, $id)
    {
        $user = $request->user();
        if (!$user || !$user->isAdmin()) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthorized. Admin access required.',
            ], 403);
        }

        $product = Product::findOrFail($id);

        $request->validate([
            'name' => 'sometimes|string|max:255',
            'description' => 'sometimes|string|max:2000|nullable',
            'type' => 'sometimes|in:ring,bracelet,necklace,earring,other',
            'purity' => 'sometimes|in:24k,22k,18k,14k',
            'weight_grams' => 'sometimes|numeric|min:0.01|max:999999.99',
            'size' => 'sometimes|string|max:50|nullable',
            'images' => 'sometimes|array|nullable',
            'images.*' => 'nullable|string',
            'estimated_price' => 'sometimes|nullable|numeric|min:0|max:99999999.99',
            'currency' => 'sometimes|string|in:USD,EUR,MAD',
            'owner_phone' => 'sometimes|string|max:20|nullable',
            'condition' => 'sometimes|string|in:new,used,excellent,good,fair',
            'owner_city' => 'sometimes|string|max:100|nullable',
            'is_published' => 'sometimes|boolean',
        ]);

        $updateData = [];
        
        if ($request->has('name')) {
            $updateData['name'] = $request->name;
        }
        if ($request->has('description')) {
            $updateData['description'] = $request->description;
        }
        if ($request->has('type')) {
            $updateData['type'] = $request->type;
        }
        if ($request->has('purity')) {
            $updateData['purity'] = $request->purity;
        }
        if ($request->has('weight_grams')) {
            $updateData['weight_grams'] = (float) $request->weight_grams;
        }
        if ($request->has('size')) {
            $updateData['size'] = $request->size;
        }
        if ($request->has('images')) {
            $updateData['images'] = $this->processImages($request->images ?? []);
        }
        if ($request->has('estimated_price')) {
            $updateData['estimated_price'] = $request->estimated_price !== null 
                ? (float) $request->estimated_price 
                : null;
        }
        if ($request->has('currency')) {
            $updateData['currency'] = $request->currency;
        }
        if ($request->has('owner_phone')) {
            $updateData['owner_phone'] = $request->owner_phone;
        }
        if ($request->has('condition')) {
            $updateData['condition'] = $request->condition;
        }
        if ($request->has('owner_city')) {
            $updateData['owner_city'] = $request->owner_city;
        }
        if ($request->has('is_published')) {
            $updateData['is_published'] = $request->is_published;
        }
        
        $product->update($updateData);

        return response()->json([
            'success' => true,
            'data' => $product,
        ]);
    }

    public function destroy($id)
    {
        $user = request()->user();
        if (!$user || !$user->isAdmin()) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthorized. Admin access required.',
            ], 403);
        }

        $product = Product::findOrFail($id);
        $product->delete();

        return response()->json([
            'success' => true,
            'message' => 'Product deleted successfully',
        ]);
    }

    /**
     * Process images array - convert base64 data URIs to stored file URLs
     */
    private function processImages(array $images): array
    {
        $processed = [];
        
        foreach ($images as $image) {
            if (empty($image)) {
                continue;
            }
            
            // If it's already a URL, keep it
            if (filter_var($image, FILTER_VALIDATE_URL)) {
                $processed[] = $image;
                continue;
            }
            
            // If it's a base64 data URI, decode and store it
            if (preg_match('/^data:image\/(\w+);base64,(.+)$/', $image, $matches)) {
                $extension = $matches[1];
                $imageData = base64_decode($matches[2]);
                
                if ($imageData !== false) {
                    $filename = 'products/' . Str::random(40) . '.' . $extension;
                    Storage::disk('public')->put($filename, $imageData);
                    $url = Storage::url($filename);
                    // Ensure absolute URL
                    if (!filter_var($url, FILTER_VALIDATE_URL)) {
                        $url = url($url);
                    }
                    $processed[] = $url;
                }
            } else {
                // If it's a local URI (from Android), try to handle it
                // For now, just skip invalid formats
                continue;
            }
        }
        
        return $processed;
    }
}

