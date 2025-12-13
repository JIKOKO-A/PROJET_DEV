<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Product extends Model
{
    use HasFactory;

    protected $fillable = [
        'admin_id',
        'name',
        'description',
        'type',
        'purity',
        'weight_grams',
        'size',
        'images',
        'estimated_price',
        'currency',
        'owner_phone',
        'condition',
        'owner_city',
        'is_published',
    ];

    protected $casts = [
        'images' => 'array',
        'weight_grams' => 'decimal:2',
        'estimated_price' => 'decimal:2',
        'is_published' => 'boolean',
    ];
    
    /**
     * Accessor to normalize image URLs for Android emulator
     * Note: This works with the 'array' cast - Laravel casts first, then applies accessor
     */
    public function getImagesAttribute($value)
    {
        // If value is already an array (from cast), use it directly
        // Otherwise decode JSON
        $images = is_array($value) ? $value : (json_decode($value, true) ?? []);
        
        if (empty($images) || !is_array($images)) {
            return [];
        }
        
        // Normalize each image URL
        return array_map(function ($imageUrl) {
            if (empty($imageUrl) || !is_string($imageUrl)) {
                return $imageUrl;
            }
            
            // Replace localhost/127.0.0.1 with 10.0.2.2 for Android emulator
            return preg_replace('/https?:\/\/(localhost|127\.0\.0\.1)(:\d+)/', 'http://10.0.2.2$2', $imageUrl);
        }, $images);
    }

    public function admin()
    {
        return $this->belongsTo(User::class, 'admin_id');
    }
}

