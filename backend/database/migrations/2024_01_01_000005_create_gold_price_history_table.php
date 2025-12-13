<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('gold_price_history', function (Blueprint $table) {
            $table->id();
            $table->enum('purity', ['24k', '22k', '18k', '14k']);
            $table->decimal('price', 10, 2);
            $table->string('currency', 3)->default('USD');
            $table->date('date_recorded');
            $table->timestamps();
            
            $table->index(['purity', 'date_recorded']);
            $table->index('date_recorded');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('gold_price_history');
    }
};

