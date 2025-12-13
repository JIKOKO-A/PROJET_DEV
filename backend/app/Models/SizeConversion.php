<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class SizeConversion extends Model
{
    use HasFactory;

    protected $fillable = [
        'diameter_mm',
        'circumference_mm',
        'size_us',
        'size_uk',
        'size_eu',
        'size_asia',
    ];

    protected $casts = [
        'diameter_mm' => 'decimal:2',
        'circumference_mm' => 'decimal:2',
        'size_us' => 'decimal:2',
        'size_uk' => 'decimal:2',
        'size_eu' => 'decimal:2',
        'size_asia' => 'decimal:2',
    ];
}

