<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class CalculatePriceRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'weight_grams' => 'required|numeric|min:0.01',
            'purity' => 'required|in:24k,22k,18k,14k',
            'making_charges_percent' => 'sometimes|numeric|min:0|max:50',
            'currency' => 'sometimes|string|in:USD,EUR,MAD',
            'size' => 'sometimes|numeric|min:0',
        ];
    }
}

