<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('user_measurements', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            $table->enum('type', ['ring', 'bracelet']);
            $table->decimal('size', 8, 2);
            $table->string('unit', 10); // mm, cm, inches, US, EU, UK
            $table->decimal('diameter_mm', 8, 2)->nullable();
            $table->decimal('circumference_mm', 8, 2)->nullable();
            $table->json('converted_sizes')->nullable(); // Store all converted sizes
            $table->text('notes')->nullable();
            $table->timestamps();
            
            $table->index('user_id');
            $table->index('type');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('user_measurements');
    }
};

