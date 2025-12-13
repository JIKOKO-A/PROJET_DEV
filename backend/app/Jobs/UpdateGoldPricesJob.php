<?php

namespace App\Jobs;

use App\Services\GoldPriceService;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Foundation\Bus\Dispatchable;
use Illuminate\Queue\InteractsWithQueue;
use Illuminate\Queue\SerializesModels;
use Illuminate\Support\Facades\Log;

class UpdateGoldPricesJob implements ShouldQueue
{
    use Dispatchable, InteractsWithQueue, Queueable, SerializesModels;

    public function handle(GoldPriceService $goldPriceService): void
    {
        Log::info('Updating gold prices...');
        
        $success = $goldPriceService->updatePrices();
        
        if ($success) {
            Log::info('Gold prices updated successfully');
        } else {
            Log::error('Failed to update gold prices');
        }
    }
}

