<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('size_conversions', function (Blueprint $table) {
            $table->id();
            $table->decimal('diameter_mm', 8, 2);
            $table->decimal('circumference_mm', 8, 2);
            $table->decimal('size_us', 5, 2);
            $table->decimal('size_uk', 5, 2);
            $table->decimal('size_eu', 5, 2);
            $table->decimal('size_asia', 5, 2)->nullable();
            $table->timestamps();
            
            $table->index('diameter_mm');
            $table->index('circumference_mm');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('size_conversions');
    }
};

