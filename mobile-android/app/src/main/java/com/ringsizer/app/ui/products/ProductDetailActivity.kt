package com.ringsizer.app.ui.products

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.ringsizer.app.R
import com.ringsizer.app.databinding.ActivityProductDetailBinding
import com.ringsizer.app.data.model.Product
import com.ringsizer.app.data.remote.ApiService
import kotlinx.coroutines.launch

class ProductDetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProductDetailBinding
    private lateinit var product: Product
    private lateinit var imageAdapter: ProductImagePagerAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        // Get product from intent or product ID
        val productFromIntent = intent.getParcelableExtra<Product>("product")
        val productId = intent.getIntExtra("product_id", -1).takeIf { it != -1 }
        
        if (productFromIntent != null) {
            product = productFromIntent
            setupViews()
            displayProductInfo()
        } else if (productId != null) {
            // Fetch product from API
            loadProductFromApi(productId)
        } else {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
    
    private fun setupViews() {
        // Setup image viewpager
        imageAdapter = ProductImagePagerAdapter(product.images ?: emptyList())
        binding.viewPagerImages.adapter = imageAdapter
        binding.viewPagerImages.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        
        // Setup dots indicator
        if (product.images?.size ?: 0 > 1) {
            TabLayoutMediator(binding.tabLayoutDots, binding.viewPagerImages) { _, _ -> }.attach()
        } else {
            binding.tabLayoutDots.visibility = View.GONE
        }
        
        // Call button
        binding.btnCall.setOnClickListener {
            product.ownerPhone?.let { phone ->
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phone")
                }
                startActivity(intent)
            } ?: run {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun displayProductInfo() {
        supportActionBar?.title = product.name
        
        // Basic info
        binding.tvProductName.text = product.name
        binding.tvDescription.text = product.description ?: "No description available"
        binding.tvType.text = "Type: ${product.type.replaceFirstChar { it.titlecaseChar() }}"
        binding.tvPurity.text = "Purity: ${product.purity}"
        binding.tvWeight.text = "Weight: ${product.weightGrams}g"
        
        // Size
        if (!product.size.isNullOrEmpty()) {
            binding.tvSize.text = "Size: ${product.size}"
            binding.tvSize.visibility = View.VISIBLE
        } else {
            binding.tvSize.visibility = View.GONE
        }
        
        // Price
        val price = product.currentEstimatedPrice ?: product.estimatedPrice ?: 0.0
        binding.tvPrice.text = com.ringsizer.app.util.CurrencyExtensions.formatPrice(price, product.currency)
        
        // Condition
        val condition = product.condition
        if (!condition.isNullOrEmpty()) {
            val conditionText = when (condition.lowercase()) {
                "new" -> "New"
                "used" -> "Used"
                "excellent" -> "Excellent"
                "good" -> "Good"
                "fair" -> "Fair"
                else -> condition.replaceFirstChar { it.titlecaseChar() }
            }
            binding.tvCondition.text = "Condition: $conditionText"
            binding.tvCondition.visibility = View.VISIBLE
        } else {
            binding.tvCondition.visibility = View.GONE
        }
        
        // Owner info
        val layoutOwnerPhone = binding.root.findViewById<View>(R.id.layoutOwnerPhone)
        val layoutOwnerCity = binding.root.findViewById<View>(R.id.layoutOwnerCity)
        
        if (!product.ownerPhone.isNullOrEmpty()) {
            binding.tvOwnerPhone.text = "Phone: ${product.ownerPhone}"
            layoutOwnerPhone?.visibility = View.VISIBLE
            binding.btnCall.visibility = View.VISIBLE
        } else {
            layoutOwnerPhone?.visibility = View.GONE
            binding.btnCall.visibility = View.GONE
        }
        
        if (!product.ownerCity.isNullOrEmpty()) {
            binding.tvOwnerCity.text = "City: ${product.ownerCity}"
            layoutOwnerCity?.visibility = View.VISIBLE
        } else {
            layoutOwnerCity?.visibility = View.GONE
        }
        
        // Hide owner section if no info
        if (product.ownerPhone.isNullOrEmpty() && product.ownerCity.isNullOrEmpty()) {
            binding.cardOwnerInfo.visibility = View.GONE
        }
    }
    
    private fun loadProductFromApi(productId: Int) {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                val response = ApiService.api.getProduct(productId)
                
                if (response.isSuccessful && response.body() != null) {
                    product = response.body()!!.data
                    setupViews()
                    displayProductInfo()
                } else {
                    Toast.makeText(this@ProductDetailActivity, "Failed to load product", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(this@ProductDetailActivity, e, "Failed to load product")
                finish()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

