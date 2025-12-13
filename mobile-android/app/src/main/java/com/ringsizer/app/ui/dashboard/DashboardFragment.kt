package com.ringsizer.app.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.ringsizer.app.R
import com.ringsizer.app.databinding.FragmentDashboardBinding
import com.ringsizer.app.data.model.GoldPrice
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.ui.bracelet.BraceletCalculatorActivity
import com.ringsizer.app.ui.gold.GoldCalculatorActivity
import com.ringsizer.app.ui.ring.RingCalculatorActivity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment() {
    
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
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
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Load saved currency preference or default to MAD
        selectedCurrency = com.ringsizer.app.util.PreferenceManager(requireContext()).getCurrency()
        
        setupClickListeners()
        setupCurrencySelector()
        loadGoldPrices()
    }
    
    private fun setupCurrencySelector() {
        binding.btnCurrencySelector.text = selectedCurrency
        binding.tvGoldPricesTitle.text = "Gold Prices ($selectedCurrency)"
        binding.btnCurrencySelector.setOnClickListener {
            showCurrencyDialog()
        }
    }
    
    private fun showCurrencyDialog() {
        val currencies = arrayOf("MAD", "USD", "EUR")
        val currentIndex = currencies.indexOf(selectedCurrency)
        
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Currency")
            .setSingleChoiceItems(currencies, currentIndex) { dialog, which ->
                selectedCurrency = currencies[which]
                binding.btnCurrencySelector.text = selectedCurrency
                binding.tvGoldPricesTitle.text = "Gold Prices ($selectedCurrency)"
                // Save currency preference
                com.ringsizer.app.util.PreferenceManager(requireContext()).saveCurrency(selectedCurrency)
                loadGoldPrices()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun loadGoldPrices() {
        if (_binding == null) return
        
        lifecycleScope.launch {
            try {
                val response = ApiService.api.getCurrentGoldPrices(selectedCurrency)
                
                if (_binding == null) return@launch
                
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        val responseData = body.data
                        val prices = parseGoldPricesResponse(responseData)
                        if (_binding != null) {
                            displayGoldPrices(prices)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Silently fail - prices are optional on dashboard
                if (_binding != null) {
                    binding.cardGoldPrices.visibility = View.GONE
                }
            }
        }
    }
    
    private fun parseGoldPricesResponse(data: Any): List<GoldPrice> {
        return try {
            when (data) {
                is List<*> -> {
                    val prices = data.filterIsInstance<GoldPrice>()
                    if (prices.isEmpty() && data.isNotEmpty()) {
                        // Manual conversion if filtering failed
                        val gson = com.google.gson.Gson()
                        data.mapNotNull { item ->
                            try {
                                when (item) {
                                    is GoldPrice -> item
                                    is Map<*, *> -> {
                                        val json = gson.toJson(item)
                                        gson.fromJson(json, GoldPrice::class.java)
                                    }
                                    else -> null
                                }
                            } catch (e: Exception) {
                                null
                            }
                        }
                    } else {
                        prices
                    }
                }
                is Map<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    val currencyData = (data[selectedCurrency] as? List<*>)
                    if (currencyData != null) {
                        val prices = currencyData.filterIsInstance<GoldPrice>()
                        if (prices.isEmpty() && currencyData.isNotEmpty()) {
                            val gson = com.google.gson.Gson()
                            currencyData.mapNotNull { item ->
                                try {
                                    when (item) {
                                        is GoldPrice -> item
                                        is Map<*, *> -> {
                                            val json = gson.toJson(item)
                                            gson.fromJson(json, GoldPrice::class.java)
                                        }
                                        else -> null
                                    }
                                } catch (e: Exception) {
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
                else -> emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun displayGoldPrices(prices: List<GoldPrice>) {
        if (prices.isEmpty()) {
            binding.cardGoldPrices.visibility = View.GONE
            return
        }
        
        binding.cardGoldPrices.visibility = View.VISIBLE
        val currencyFormat = getCurrencyFormat(selectedCurrency)
        
        prices.forEach { price ->
            val formattedPrice = currencyFormat.format(price.pricePerGram)
            when (price.purity) {
                "24k" -> binding.tvPrice24k.text = "${price.purity}: $formattedPrice/g"
                "22k" -> binding.tvPrice22k.text = "${price.purity}: $formattedPrice/g"
                "18k" -> binding.tvPrice18k.text = "${price.purity}: $formattedPrice/g"
                "14k" -> binding.tvPrice14k.text = "${price.purity}: $formattedPrice/g"
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.cardRingCalculator.setOnClickListener {
            startActivity(Intent(requireContext(), RingCalculatorActivity::class.java))
        }
        
        binding.cardBraceletCalculator.setOnClickListener {
            startActivity(Intent(requireContext(), BraceletCalculatorActivity::class.java))
        }
        
        binding.cardGoldCalculator.setOnClickListener {
            startActivity(Intent(requireContext(), GoldCalculatorActivity::class.java))
        }
        
        binding.cardProducts.setOnClickListener {
            // Switch to products tab in bottom navigation
            (requireActivity() as? com.ringsizer.app.ui.main.MainActivity)?.selectBottomNavigationItem(R.id.nav_products)
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
