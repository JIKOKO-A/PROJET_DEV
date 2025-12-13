<?php

namespace App\Console\Commands;

use App\Jobs\UpdateGoldPricesJob;
use Illuminate\Console\Command;

class UpdateGoldPrices extends Command
{
    /**
     * The name and signature of the console command.
     *
     * @var string
     */
    protected $signature = 'gold:update {--currency= : Update prices for specific currency (USD, EUR, MAD)}';

    /**
     * The console command description.
     *
     * @var string
     */
    protected $description = 'Manually update gold prices from GoldAPI.io';

    /**
     * Execute the console command.
     */
    public function handle()
    {
        $currency = $this->option('currency');
        $this->info('Updating gold prices' . ($currency ? " for {$currency}" : ' for all currencies') . '...');

        try {
            $service = app(\App\Services\GoldPriceService::class);
            $success = $service->updatePrices($currency);

            if ($success) {
                $count = \App\Models\GoldPrice::count();
                $this->info("✓ Gold prices updated successfully! Found $count price entries.");
                
                // Display the prices grouped by currency
                $prices = \App\Models\GoldPrice::orderBy('currency')->orderBy('purity')->get();
                
                foreach ($prices->groupBy('currency') as $curr => $currencyPrices) {
                    $this->info("\n{$curr} Prices:");
                    $this->table(
                        ['Purity', 'Price/Gram', 'Updated At'],
                        $currencyPrices->map(function ($price) {
                            return [
                                $price->purity,
                                number_format($price->price_per_gram, 2) . ' ' . $price->currency,
                                $price->updated_at->format('Y-m-d H:i:s'),
                            ];
                        })
                    );
                }
            } else {
                $this->warn('Failed to update gold prices. Check your GOLDAPI_KEY in .env file.');
            }
        } catch (\Exception $e) {
            $this->error('Failed to update gold prices: ' . $e->getMessage());
            return 1;
        }

        return 0;
    }

}

