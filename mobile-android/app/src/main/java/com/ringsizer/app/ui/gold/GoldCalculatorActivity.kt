package com.ringsizer.app.ui.gold

import android.os.Bundle
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ringsizer.app.databinding.ActivityGoldCalculatorBinding
import com.ringsizer.app.data.model.PriceCalculationRequest
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.util.PriceCalculator
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class GoldCalculatorActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityGoldCalculatorBinding
    private var selectedCurrency = "MAD"
    private val supportedCurrencies = listOf("USD", "EUR", "MAD")
    
    private fun getCurrencyFormat(currency: String): NumberFormat {
        return when (currency) {
            "USD" -> NumberFormat.getCurrencyInstance(Locale.US)
            "EUR" -> NumberFormat.getCurrencyInstance(Locale.GERMANY)
            "MAD" -> {
                val format = NumberFormat.getCurrencyInstance(Locale("ar", "MA"))
                format.currency = java.util.Currency.getInstance("MAD")
                format
            }
            else -> NumberFormat.getCurrencyInstance(Locale.US)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoldCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.title = "Gold Value Calculator"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        // Load saved currency preference or default to MAD
        selectedCurrency = com.ringsizer.app.util.PreferenceManager(this).getCurrency()
        
        setupSlider()
        setupClickListeners()
        setupCurrencySelector()
        loadGoldPrices()
    }
    
    private fun setupSlider() {
        binding.sliderMakingCharges.stepSize = 1f
    }
    
    private fun setupCurrencySelector() {
        binding.btnCurrencySelector.text = selectedCurrency
        binding.tvGoldPricesTitle.text = "Current Gold Prices ($selectedCurrency)"
        binding.btnCurrencySelector.setOnClickListener {
            showCurrencyDialog()
        }
    }
    
    private fun showCurrencyDialog() {
        val currencies = arrayOf("MAD", "USD", "EUR")
        val currentIndex = currencies.indexOf(selectedCurrency)
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Select Currency")
            .setSingleChoiceItems(currencies, currentIndex) { dialog, which ->
                selectedCurrency = currencies[which]
                binding.btnCurrencySelector.text = selectedCurrency
                binding.tvGoldPricesTitle.text = "Current Gold Prices ($selectedCurrency)"
                // Save currency preference
                com.ringsizer.app.util.PreferenceManager(this).saveCurrency(selectedCurrency)
                loadGoldPrices()
                // Recalculate if weight is already entered
                if (binding.etWeight.text.toString().isNotEmpty()) {
                    calculatePrice()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun setupClickListeners() {
        binding.btnCalculate.setOnClickListener {
            calculatePrice()
        }
        
        binding.sliderMakingCharges.addOnChangeListener { _, _, _ ->
            binding.tvMakingCharges.text = "Making Charges: ${binding.sliderMakingCharges.value.toInt()}%"
            if (binding.etWeight.text.toString().isNotEmpty()) {
                calculatePrice()
            }
        }
        
        // Recalculate when size changes
        binding.etSize.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && binding.etWeight.text.toString().isNotEmpty()) {
                calculatePrice()
            }
        }
        
        // Also recalculate on text change (for real-time updates)
        binding.etSize.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                if (binding.etWeight.text.toString().isNotEmpty()) {
                    calculatePrice()
                }
            }
        })
    }
    
    private fun loadGoldPrices() {
        lifecycleScope.launch {
            try {
                // Show loading state
                binding.tvPrice24k.text = "24k: Loading..."
                binding.tvPrice22k.text = "22k: Loading..."
                binding.tvPrice18k.text = "18k: Loading..."
                binding.tvPrice14k.text = "14k: Loading..."
                
                android.util.Log.d("GoldCalculator", "Loading prices for currency: $selectedCurrency")
                val response = ApiService.api.getCurrentGoldPrices(selectedCurrency)
                
                android.util.Log.d("GoldCalculator", "Response code: ${response.code()}, Success: ${response.isSuccessful}")
                
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    android.util.Log.d("GoldCalculator", "Response body success: ${body.success}")
                    val responseData = body.data
                    android.util.Log.d("GoldCalculator", "Response data type: ${responseData?.javaClass?.simpleName}")
                    android.util.Log.d("GoldCalculator", "Response data: $responseData")
                    
                    val prices = parseGoldPricesResponse(responseData)
                    android.util.Log.d("GoldCalculator", "Parsed prices count: ${prices.size}")
                    
                    if (prices.isNotEmpty()) {
                        displayGoldPrices(prices)
                    } else {
                        // No prices found - check if we need to update prices
                        android.util.Log.w("GoldCalculator", "No prices found for currency: $selectedCurrency")
                        binding.tvPrice24k.text = "24k: Not available"
                        binding.tvPrice22k.text = "22k: Not available"
                        binding.tvPrice18k.text = "18k: Not available"
                        binding.tvPrice14k.text = "14k: Not available"
                        Toast.makeText(this@GoldCalculatorActivity, "Gold prices not available. Please update prices in backend.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    // API call failed
                    val errorMsg = try {
                        val errorBody = response.errorBody()?.string()
                        android.util.Log.e("GoldCalculator", "Error body: $errorBody")
                        errorBody ?: "Failed to load prices: ${response.code()}"
                    } catch (e: Exception) {
                        "Failed to load prices: ${response.code()}"
                    }
                    android.util.Log.e("GoldCalculator", "API call failed: $errorMsg")
                    binding.tvPrice24k.text = "24k: Error"
                    binding.tvPrice22k.text = "22k: Error"
                    binding.tvPrice18k.text = "18k: Error"
                    binding.tvPrice14k.text = "14k: Error"
                    Toast.makeText(this@GoldCalculatorActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                android.util.Log.e("GoldCalculator", "Exception loading prices: ${e.message}", e)
                // Show error state
                binding.tvPrice24k.text = "24k: Error"
                binding.tvPrice22k.text = "22k: Error"
                binding.tvPrice18k.text = "18k: Error"
                binding.tvPrice14k.text = "14k: Error"
                Toast.makeText(this@GoldCalculatorActivity, "Failed to load gold prices: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun parseGoldPricesResponse(data: Any): List<com.ringsizer.app.data.model.GoldPrice> {
        return try {
            when (data) {
                is List<*> -> {
                    // The deserializer should have already converted this to List<GoldPrice>
                    // But if not, try to filter and cast
                    val prices = data.filterIsInstance<com.ringsizer.app.data.model.GoldPrice>()
                    if (prices.isEmpty() && data.isNotEmpty()) {
                        // If filtering failed, try manual conversion
                        val gson = com.google.gson.Gson()
                        data.mapNotNull { item ->
                            try {
                                when (item) {
                                    is com.ringsizer.app.data.model.GoldPrice -> item
                                    is Map<*, *> -> {
                                        val json = gson.toJson(item)
                                        gson.fromJson(json, com.ringsizer.app.data.model.GoldPrice::class.java)
                                    }
                                    else -> {
                                        val json = gson.toJson(item)
                                        gson.fromJson(json, com.ringsizer.app.data.model.GoldPrice::class.java)
                                    }
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("GoldCalculator", "Error parsing price: ${e.message}")
                                null
                            }
                        }
                    } else {
                        prices
                    }
                }
                is Map<*, *> -> {
                    // If grouped by currency, extract the selected currency
                    @Suppress("UNCHECKED_CAST")
                    val currencyData = (data[selectedCurrency] as? List<*>)
                    if (currencyData != null) {
                        val prices = currencyData.filterIsInstance<com.ringsizer.app.data.model.GoldPrice>()
                        if (prices.isEmpty() && currencyData.isNotEmpty()) {
                            val gson = com.google.gson.Gson()
                            currencyData.mapNotNull { item ->
                                try {
                                    when (item) {
                                        is com.ringsizer.app.data.model.GoldPrice -> item
                                        is Map<*, *> -> {
                                            val json = gson.toJson(item)
                                            gson.fromJson(json, com.ringsizer.app.data.model.GoldPrice::class.java)
                                        }
                                        else -> null
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("GoldCalculator", "Error parsing price: ${e.message}")
                                    null
                                }
                            }
                        } else {
                            prices
                        }
                    } else {
                        emptyList()
                    }
                }
                else -> {
                    android.util.Log.w("GoldCalculator", "Unknown data type: ${data.javaClass.simpleName}")
                    emptyList()
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("GoldCalculator", "Error parsing gold prices: ${e.message}", e)
            emptyList()
        }
    }
    
    private fun displayGoldPrices(prices: List<com.ringsizer.app.data.model.GoldPrice>) {
        val currencyFormat = getCurrencyFormat(selectedCurrency)
        
        // Create a map for quick lookup
        val priceMap = prices.associateBy { it.purity }
        
        // Update each price display, or show "Not available" if not found
        binding.tvPrice24k.text = priceMap["24k"]?.let { 
            "${it.purity}: ${currencyFormat.format(it.pricePerGram)}/g"
        } ?: "24k: Not available"
        
        binding.tvPrice22k.text = priceMap["22k"]?.let { 
            "${it.purity}: ${currencyFormat.format(it.pricePerGram)}/g"
        } ?: "22k: Not available"
        
        binding.tvPrice18k.text = priceMap["18k"]?.let { 
            "${it.purity}: ${currencyFormat.format(it.pricePerGram)}/g"
        } ?: "18k: Not available"
        
        binding.tvPrice14k.text = priceMap["14k"]?.let { 
            "${it.purity}: ${currencyFormat.format(it.pricePerGram)}/g"
        } ?: "14k: Not available"
    }
    
    private fun calculatePrice() {
        val weightStr = binding.etWeight.text.toString()
        if (weightStr.isEmpty()) {
            binding.tvResult.visibility = android.view.View.GONE
            return
        }
        
        val weight = weightStr.toDoubleOrNull()
        if (weight == null || weight <= 0) {
            binding.etWeight.error = "Enter a valid weight"
            return
        }
        
        val purity = when (binding.rgPurity.checkedRadioButtonId) {
            binding.rb24k.id -> "24k"
            binding.rb22k.id -> "22k"
            binding.rb18k.id -> "18k"
            binding.rb14k.id -> "14k"
            else -> "24k"
        }
        
        val makingChargesPercent = binding.sliderMakingCharges.value.toDouble()
        
        // Get size if provided (optional)
        val sizeStr = binding.etSize.text.toString()
        val size = sizeStr.toDoubleOrNull()?.takeIf { it > 0 }
        
        lifecycleScope.launch {
            try {
                val request = PriceCalculationRequest(
                    weightGrams = weight,
                    purity = purity,
                    makingChargesPercent = makingChargesPercent,
                    currency = selectedCurrency,
                    size = size
                )
                
                val response = ApiService.api.calculatePrice(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success) {
                        val calculation = body.data
                        displayResult(calculation)
                    } else {
                        Toast.makeText(this@GoldCalculatorActivity, "Calculation failed", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorMsg = try {
                        response.errorBody()?.string() ?: "Calculation failed: ${response.code()}"
                    } catch (e: Exception) {
                        "Calculation failed: ${response.code()}"
                    }
                    Toast.makeText(this@GoldCalculatorActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(this@GoldCalculatorActivity, e, "Failed to calculate price")
            }
        }
    }
    
    private fun displayResult(calculation: com.ringsizer.app.data.model.PriceCalculationData) {
        binding.tvResult.visibility = android.view.View.VISIBLE
        val currencyFormat = getCurrencyFormat(calculation.currency)
        binding.tvTotalValue.text = currencyFormat.format(calculation.totalValue)
        
        // Show adjusted gold value if size was used, otherwise show pure gold value
        val goldValueToShow = calculation.adjustedGoldValue ?: calculation.pureGoldValue
        binding.tvPureGoldValue.text = if (calculation.size != null && calculation.sizeMultiplier != null) {
            "Gold Value (Size ${calculation.size}): ${currencyFormat.format(goldValueToShow)}"
        } else {
            "Pure Gold: ${currencyFormat.format(calculation.pureGoldValue)}"
        }
        
        binding.tvMakingChargesAmount.text = "Making Charges: ${currencyFormat.format(calculation.makingCharges)}"
        binding.tvPricePerGram.text = "Price/Gram: ${currencyFormat.format(calculation.pricePerGram)}"
        
        // Show size multiplier info if available
        if (calculation.size != null && calculation.sizeMultiplier != null) {
            val multiplierPercent = ((calculation.sizeMultiplier - 1.0) * 100).let {
                if (it >= 0) "+${String.format("%.1f", it)}%" else String.format("%.1f", it) + "%"
            }
            // You could add a TextView to show this, or include it in the existing text
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
