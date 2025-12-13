<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('products', function (Blueprint $table) {
            $table->id();
            $table->foreignId('admin_id')->constrained('users')->onDelete('cascade');
            $table->string('name');
            $table->text('description')->nullable();
            $table->enum('type', ['ring', 'bracelet', 'necklace', 'earring', 'other']);
            $table->enum('purity', ['24k', '22k', '18k', '14k']);
            $table->decimal('weight_grams', 8, 2);
            $table->json('images')->nullable(); // Array of image URLs
            $table->decimal('estimated_price', 10, 2)->nullable();
            $table->boolean('is_published')->default(false);
            $table->timestamps();
            
            $table->index('type');
            $table->index('purity');
            $table->index('is_published');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('products');
    }
};

