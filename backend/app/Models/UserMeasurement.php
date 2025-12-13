<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class UserMeasurement extends Model
{
    use HasFactory;

    protected $fillable = [
        'user_id',
        'type',
        'size',
        'unit',
        'diameter_mm',
        'circumference_mm',
        'converted_sizes',
        'notes',
    ];

    protected $casts = [
        'converted_sizes' => 'array',
        'size' => 'decimal:2',
        'diameter_mm' => 'decimal:2',
        'circumference_mm' => 'decimal:2',
    ];

    public function user()
    {
        return $this->belongsTo(User::class);
    }
}

