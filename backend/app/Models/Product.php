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

    public function admin()
    {
        return $this->belongsTo(User::class, 'admin_id');
    }
}

