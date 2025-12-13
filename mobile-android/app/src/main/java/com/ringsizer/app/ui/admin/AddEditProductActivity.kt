package com.ringsizer.app.ui.admin

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ringsizer.app.databinding.ActivityAddEditProductBinding
import com.ringsizer.app.data.model.CreateProductRequest
import com.ringsizer.app.data.model.UpdateProductRequest
import com.ringsizer.app.data.model.Product
import com.ringsizer.app.data.remote.ApiService
import kotlinx.coroutines.launch

class AddEditProductActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAddEditProductBinding
    private var productId: Int? = null
    private var isEditMode = false
    private val selectedImages = mutableListOf<String>() // Store image URIs as strings
    private lateinit var imagesAdapter: ProductImagesAdapter
    
    private fun convertImageUriToBase64(uriString: String): String? {
        return try {
            val uri = Uri.parse(uriString)
            val inputStream = contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            
            bytes?.let {
                val base64 = android.util.Base64.encodeToString(it, android.util.Base64.NO_WRAP)
                // Detect image type
                val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
                val extension = when {
                    mimeType.contains("png") -> "png"
                    mimeType.contains("gif") -> "gif"
                    mimeType.contains("webp") -> "webp"
                    else -> "jpeg"
                }
                "data:image/$extension;base64,$base64"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun prepareImagesForUpload(): List<String> {
        return selectedImages.mapNotNull { uriString ->
            // If it's already a URL, keep it
            if (android.util.Patterns.WEB_URL.matcher(uriString).matches()) {
                uriString
            } else {
                // Convert local URI to base64
                convertImageUriToBase64(uriString)
            }
        }
    }
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val imageUri: Uri? = data?.data
            imageUri?.let {
                if (selectedImages.size < 5) {
                    selectedImages.add(it.toString())
                    updateImagesAdapter()
                    updateAddImageButton()
                } else {
                    Toast.makeText(this, "Maximum 5 images allowed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.title = "Add Product"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        productId = intent.getIntExtra("product_id", -1).takeIf { it != -1 }
        isEditMode = productId != null
        
        setupCurrencySpinner()
        setupConditionSpinner()
        setupImagesRecyclerView()
        
        if (isEditMode) {
            supportActionBar?.title = "Edit Product"
            loadProduct()
        }
        
        setupClickListeners()
    }

    private fun setupCurrencySpinner() {
        val currencies = arrayOf("MAD", "USD", "EUR")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCurrency.adapter = adapter
        binding.spinnerCurrency.setSelection(0) // Default to MAD
    }
    
    private fun setupConditionSpinner() {
        val conditions = arrayOf("New", "Used", "Excellent", "Good", "Fair")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, conditions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCondition.adapter = adapter
        binding.spinnerCondition.setSelection(0) // Default to New
    }

    private fun setupImagesRecyclerView() {
        imagesAdapter = ProductImagesAdapter(selectedImages.toList()) { position ->
            if (position in selectedImages.indices) {
                selectedImages.removeAt(position)
                updateImagesAdapter()
                updateAddImageButton()
            }
        }
        binding.rvImages.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvImages.adapter = imagesAdapter
        updateAddImageButton()
    }
    
    private fun updateImagesAdapter() {
        imagesAdapter = ProductImagesAdapter(selectedImages.toList()) { position ->
            if (position in selectedImages.indices) {
                selectedImages.removeAt(position)
                updateImagesAdapter()
                updateAddImageButton()
            }
        }
        binding.rvImages.adapter = imagesAdapter
    }

    private fun updateAddImageButton() {
        binding.btnAddImage.isEnabled = selectedImages.size < 5
        binding.btnAddImage.text = if (selectedImages.size < 5) {
            "Add Image (${selectedImages.size}/5)"
        } else {
            "Maximum 5 images"
        }
    }
    
    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            if (validateInput()) {
                if (isEditMode) {
                    updateProduct()
                } else {
                    createProduct()
                }
            }
        }
        
        binding.btnAddImage.setOnClickListener {
            if (selectedImages.size < 5) {
                checkPermissionAndOpenImagePicker()
            }
        }
    }

    private fun checkPermissionAndOpenImagePicker() {
        // For Android 13+ (API 33+), we don't need permission for image picker
        // The system handles it automatically
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            openImagePicker()
            return
        }
        
        // For older versions, check permission
        val permission = Manifest.permission.READ_EXTERNAL_STORAGE
        
        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            else -> {
                requestPermissionLauncher.launch(permission)
            }
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
    
    private fun validateInput(): Boolean {
        var isValid = true
        
        if (binding.etName.text.toString().trim().isEmpty()) {
            binding.etName.error = "Name is required"
            isValid = false
        }
        
        val weightStr = binding.etWeight.text.toString()
        if (weightStr.isEmpty()) {
            binding.etWeight.error = "Weight is required"
            isValid = false
        } else {
            val weight = weightStr.toDoubleOrNull()
            if (weight == null || weight <= 0) {
                binding.etWeight.error = "Enter a valid weight"
                isValid = false
            }
        }
        
        return isValid
    }
    
    private fun createProduct() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = android.view.View.VISIBLE
                binding.btnSave.isEnabled = false
                
                val type = when (binding.rgType.checkedRadioButtonId) {
                    binding.rbRing.id -> "ring"
                    binding.rbBracelet.id -> "bracelet"
                    binding.rbNecklace.id -> "necklace"
                    binding.rbEarring.id -> "earring"
                    else -> "other"
                }
                
                val purity = when (binding.rgPurity.checkedRadioButtonId) {
                    binding.rb24k.id -> "24k"
                    binding.rb22k.id -> "22k"
                    binding.rb18k.id -> "18k"
                    binding.rb14k.id -> "14k"
                    else -> "24k"
                }
                
                val selectedCurrency = binding.spinnerCurrency.selectedItem.toString()
                val selectedCondition = binding.spinnerCondition.selectedItem.toString().lowercase()
                val imagesForUpload = prepareImagesForUpload()
                
                val request = CreateProductRequest(
                    name = binding.etName.text.toString().trim(),
                    description = binding.etDescription.text.toString().takeIf { it.isNotEmpty() },
                    type = type,
                    purity = purity,
                    weightGrams = binding.etWeight.text.toString().toDouble(),
                    size = binding.etSize.text.toString().takeIf { it.isNotEmpty() },
                    images = imagesForUpload.takeIf { it.isNotEmpty() },
                    estimatedPrice = binding.etEstimatedPrice.text.toString().toDoubleOrNull(),
                    currency = selectedCurrency,
                    ownerPhone = binding.etOwnerPhone.text.toString().takeIf { it.isNotEmpty() },
                    condition = selectedCondition,
                    ownerCity = binding.etOwnerCity.text.toString().takeIf { it.isNotEmpty() },
                    isPublished = binding.switchPublished.isChecked
                )
                
                val response = ApiService.api.createProduct(request)
                
                if (response.isSuccessful) {
                    Toast.makeText(this@AddEditProductActivity, "Product created successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val errorMsg = try {
                        val errorBody = response.errorBody()?.string()
                        if (errorBody != null) {
                            // Try to parse JSON error message
                            try {
                                val errorJson = com.google.gson.Gson().fromJson(errorBody, com.google.gson.JsonObject::class.java)
                                errorJson.get("message")?.asString ?: errorBody
                            } catch (e: Exception) {
                                errorBody
                            }
                        } else {
                            "Failed to create product: ${response.code()}"
                        }
                    } catch (e: Exception) {
                        "Failed to create product: ${response.code()}"
                    }
                    Toast.makeText(this@AddEditProductActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(this@AddEditProductActivity, e, "Failed to create product")
            } finally {
                binding.progressBar.visibility = android.view.View.GONE
                binding.btnSave.isEnabled = true
            }
        }
    }
    
    private fun updateProduct() {
        if (productId == null) return
        
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = android.view.View.VISIBLE
                binding.btnSave.isEnabled = false
                
                val type = when (binding.rgType.checkedRadioButtonId) {
                    binding.rbRing.id -> "ring"
                    binding.rbBracelet.id -> "bracelet"
                    binding.rbNecklace.id -> "necklace"
                    binding.rbEarring.id -> "earring"
                    else -> "other"
                }
                
                val purity = when (binding.rgPurity.checkedRadioButtonId) {
                    binding.rb24k.id -> "24k"
                    binding.rb22k.id -> "22k"
                    binding.rb18k.id -> "18k"
                    binding.rb14k.id -> "14k"
                    else -> "24k"
                }
                
                val selectedCurrency = binding.spinnerCurrency.selectedItem.toString()
                val selectedCondition = binding.spinnerCondition.selectedItem.toString().lowercase()
                val imagesForUpload = prepareImagesForUpload()
                
                val request = UpdateProductRequest(
                    name = binding.etName.text.toString().trim(),
                    description = binding.etDescription.text.toString().takeIf { it.isNotEmpty() },
                    type = type,
                    purity = purity,
                    weightGrams = binding.etWeight.text.toString().toDoubleOrNull(),
                    size = binding.etSize.text.toString().takeIf { it.isNotEmpty() },
                    images = imagesForUpload.takeIf { it.isNotEmpty() },
                    estimatedPrice = binding.etEstimatedPrice.text.toString().toDoubleOrNull(),
                    currency = selectedCurrency,
                    ownerPhone = binding.etOwnerPhone.text.toString().takeIf { it.isNotEmpty() },
                    condition = selectedCondition,
                    ownerCity = binding.etOwnerCity.text.toString().takeIf { it.isNotEmpty() },
                    isPublished = binding.switchPublished.isChecked
                )
                
                val response = ApiService.api.updateProduct(productId!!, request)
                
                if (response.isSuccessful) {
                    Toast.makeText(this@AddEditProductActivity, "Product updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val errorMsg = try {
                        val errorBody = response.errorBody()?.string()
                        if (errorBody != null) {
                            // Try to parse JSON error message
                            try {
                                val errorJson = com.google.gson.Gson().fromJson(errorBody, com.google.gson.JsonObject::class.java)
                                errorJson.get("message")?.asString ?: errorBody
                            } catch (e: Exception) {
                                errorBody
                            }
                        } else {
                            "Failed to update product: ${response.code()}"
                        }
                    } catch (e: Exception) {
                        "Failed to update product: ${response.code()}"
                    }
                    Toast.makeText(this@AddEditProductActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(this@AddEditProductActivity, e, "Failed to update product")
            } finally {
                binding.progressBar.visibility = android.view.View.GONE
                binding.btnSave.isEnabled = true
            }
        }
    }
    
    private fun loadProduct() {
        if (productId == null) return
        
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = android.view.View.VISIBLE
                val response = ApiService.api.getAdminProduct(productId!!)
                
                if (response.isSuccessful && response.body() != null) {
                    val product = response.body()!!.data
                    populateForm(product)
                } else {
                    Toast.makeText(this@AddEditProductActivity, "Failed to load product", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(this@AddEditProductActivity, e, "Failed to load product")
                finish()
            } finally {
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    private fun populateForm(product: Product) {
        binding.etName.setText(product.name)
        binding.etDescription.setText(product.description ?: "")
        binding.etWeight.setText(product.weightGrams.toString())
        binding.etSize.setText(product.size ?: "")
        binding.etEstimatedPrice.setText(product.estimatedPrice?.toString() ?: "")
        binding.etOwnerPhone.setText(product.ownerPhone ?: "")
        binding.etOwnerCity.setText(product.ownerCity ?: "")
        binding.switchPublished.isChecked = product.isPublished
        
        // Set currency spinner
            val currency = product.currency ?: "MAD"
            val currencies = arrayOf("MAD", "USD", "EUR")
        val currencyIndex = currencies.indexOf(currency)
        if (currencyIndex >= 0) {
            binding.spinnerCurrency.setSelection(currencyIndex)
        }
        
        // Set condition spinner
        val condition = product.condition ?: "new"
        val conditions = arrayOf("New", "Used", "Excellent", "Good", "Fair")
        val conditionIndex = conditions.indexOfFirst { it.lowercase() == condition }
        if (conditionIndex >= 0) {
            binding.spinnerCondition.setSelection(conditionIndex)
        }
        
        // Load images
        product.images?.let {
            selectedImages.clear()
            selectedImages.addAll(it)
            updateImagesAdapter()
            updateAddImageButton()
        }
        
        when (product.type) {
            "ring" -> binding.rbRing.isChecked = true
            "bracelet" -> binding.rbBracelet.isChecked = true
            "necklace" -> binding.rbNecklace.isChecked = true
            "earring" -> binding.rbEarring.isChecked = true
            else -> binding.rbOther.isChecked = true
        }
        
        when (product.purity) {
            "24k" -> binding.rb24k.isChecked = true
            "22k" -> binding.rb22k.isChecked = true
            "18k" -> binding.rb18k.isChecked = true
            "14k" -> binding.rb14k.isChecked = true
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

