package com.ringsizer.app.ui.bracelet

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ringsizer.app.databinding.ActivityBraceletCalculatorBinding
import com.ringsizer.app.data.model.MeasurementRequest
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.util.SizeCalculator
import kotlinx.coroutines.launch

class BraceletCalculatorActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityBraceletCalculatorBinding
    private var sizeResult: Map<String, Double>? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBraceletCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.title = "Bracelet Calculator"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnCalculate.setOnClickListener {
            calculateSize()
        }
        
        binding.rgFitType.setOnCheckedChangeListener { _, _ ->
            if (binding.etWristSize.text.toString().isNotEmpty()) {
                calculateSize()
            }
        }
        
        binding.btnSave.setOnClickListener {
            saveMeasurement()
        }
    }
    
    private fun calculateSize() {
        val wristSizeStr = binding.etWristSize.text.toString()
        if (wristSizeStr.isEmpty()) {
            binding.tvResult.visibility = android.view.View.GONE
            return
        }
        
        val wristSize = wristSizeStr.toDoubleOrNull()
        if (wristSize == null || wristSize < 10 || wristSize > 30) {
            binding.etWristSize.error = "Enter a valid size (10-30 cm)"
            return
        }
        
        val fitType = when (binding.rgFitType.checkedRadioButtonId) {
            binding.rbSnug.id -> "snug"
            binding.rbComfortable.id -> "comfortable"
            binding.rbLoose.id -> "loose"
            else -> "comfortable"
        }
        
        sizeResult = SizeCalculator.wristToBraceletSize(wristSize, fitType)
        displayResult()
    }
    
    private fun displayResult() {
        sizeResult?.let { result ->
            binding.tvResult.visibility = android.view.View.VISIBLE
            binding.tvWristSize.text = String.format("Wrist: %.1f cm", result["wrist_circumference_cm"] ?: 0.0)
            binding.tvBraceletSize.text = String.format("Bracelet: %.1f cm", result["bracelet_circumference_cm"] ?: 0.0)
            binding.tvFitType.text = "Fit: ${getFitTypeText()}"
        }
    }
    
    private fun getFitTypeText(): String {
        return when (binding.rgFitType.checkedRadioButtonId) {
            binding.rbSnug.id -> "Snug"
            binding.rbComfortable.id -> "Comfortable"
            binding.rbLoose.id -> "Loose"
            else -> "Comfortable"
        }
    }
    
    private fun saveMeasurement() {
        if (sizeResult == null) {
            Toast.makeText(this, "Please calculate size first", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            try {
                val measurement = MeasurementRequest(
                    type = "bracelet",
                    wristCircumferenceCm = sizeResult!!["wrist_circumference_cm"],
                    fitType = getFitTypeText().lowercase(),
                    notes = binding.etNotes.text.toString().takeIf { it.isNotEmpty() }
                )
                
                val response = ApiService.api.saveMeasurement(measurement)
                if (response.isSuccessful) {
                    Toast.makeText(this@BraceletCalculatorActivity, "Measurement saved", Toast.LENGTH_SHORT).show()
                    binding.etNotes.setText("")
                } else {
                    Toast.makeText(this@BraceletCalculatorActivity, "Failed to save", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(this@BraceletCalculatorActivity, e, "Failed to save measurement")
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
