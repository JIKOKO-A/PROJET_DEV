<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('products', function (Blueprint $table) {
            $table->string('size')->nullable()->after('weight_grams');
            $table->string('owner_phone')->nullable()->after('estimated_price');
            $table->enum('condition', ['new', 'used', 'excellent', 'good', 'fair'])->default('new')->after('owner_phone');
            $table->string('owner_city')->nullable()->after('condition');
        });
    }

    public function down(): void
    {
        Schema::table('products', function (Blueprint $table) {
            $table->dropColumn(['size', 'owner_phone', 'condition', 'owner_city']);
        });
    }
};
