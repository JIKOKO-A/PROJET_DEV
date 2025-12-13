<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class GoldPriceHistory extends Model
{
    use HasFactory;

    protected $table = 'gold_price_history';

    protected $fillable = [
        'purity',
        'price',
        'currency',
        'date_recorded',
    ];

    protected $casts = [
        'price' => 'decimal:2',
        'date_recorded' => 'date',
    ];
}

