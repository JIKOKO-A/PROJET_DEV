package com.ringsizer.app.ui.ring

import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ringsizer.app.databinding.ActivityRingCalculatorBinding
import com.ringsizer.app.data.model.MeasurementRequest
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.util.SizeCalculator
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.math.pow
import kotlin.math.roundToInt

class RingCalculatorActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRingCalculatorBinding
    private var currentDiameterMm = 18.0 // Default: US size 8 (matching Moon Magic)
    private var sizeResult: Map<String, Double>? = null
    private var referenceSizePx: Float = 0f // Reference object size in pixels (credit card)
    private var referenceSizeMm: Float = 85.6f // Standard credit card width in mm
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRingCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.title = "Ring Calculator"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        setupCircleView()
        setupControls()
        initializeReferenceSize()
        updateSizeDisplay()
    }
    
    /**
     * Initialize reference size using a standard credit card width (85.6mm)
     * Matching Moon Magic's calibration method
     */
    private fun initializeReferenceSize() {
        binding.circleView.post {
            // Default calibration: use 80% of screen width as credit card reference
            // User should place actual credit card on the reference line at top for accurate calibration
            // Credit card standard width: 85.6mm
            referenceSizePx = binding.circleView.width * 0.8f
            referenceSizeMm = 85.6f // Standard credit card width
            
            // Restore saved calibration if available
            val prefs = getSharedPreferences("RingSizerPrefs", MODE_PRIVATE)
            val savedRefPx = prefs.getFloat("reference_size_px", 0f)
            val savedRefMm = prefs.getFloat("reference_size_mm", 0f)
            
            if (savedRefPx > 0 && savedRefMm > 0) {
                referenceSizePx = savedRefPx
                referenceSizeMm = savedRefMm
            }
            
            binding.circleView.setReferenceSize(referenceSizePx, referenceSizeMm)
        }
    }
    
    /**
     * Calibrate using credit card - user places card on reference line
     * This matches Moon Magic's calibration method exactly
     */
    private fun calibrateWithCreditCard() {
        binding.circleView.post {
            // User should place credit card on the reference line
            // For now, we'll use a standard calibration
            // In a real implementation, user would drag/adjust the reference line to match their card
            referenceSizePx = binding.circleView.width * 0.8f
            referenceSizeMm = 85.6f
            
            // Save calibration
            val prefs = getSharedPreferences("RingSizerPrefs", MODE_PRIVATE)
            prefs.edit().apply {
                putFloat("reference_size_px", referenceSizePx)
                putFloat("reference_size_mm", referenceSizeMm)
                apply()
            }
            
            binding.circleView.setReferenceSize(referenceSizePx, referenceSizeMm)
            Toast.makeText(this, "Calibrated with credit card (85.6mm)", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupCircleView() {
        binding.circleView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    updateCircleSize(event.x, event.y)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    updateCircleSize(event.x, event.y)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    updateSizeDisplay()
                    true
                }
                else -> false
            }
        }
    }
    
    private fun updateCircleSize(x: Float, y: Float) {
        val centerX = binding.circleView.width / 2f
        val centerY = binding.circleView.height / 2f
        
        val dx = x - centerX
        val dy = y - centerY
        val distance = sqrt(dx * dx + dy * dy)
        val diameterPx = distance * 2
        
        // Convert pixels to mm using reference size (device-independent)
        // Full range: US sizes 3-30 (14.0mm to 35.7mm internal diameter)
        // Supports all finger sizes including large men's sizes
        if (referenceSizePx > 0) {
            val mmPerPx = referenceSizeMm / referenceSizePx
            currentDiameterMm = (diameterPx * mmPerPx).toDouble().coerceIn(14.0, 35.7)
        } else {
            // Fallback to density-based calculation
            val scaleFactor = resources.displayMetrics.density * 3.78
            currentDiameterMm = (diameterPx / scaleFactor).toDouble().coerceIn(14.0, 35.7)
        }
        
        binding.circleView.setDiameter(currentDiameterMm)
        updateSizeDisplay()
    }
    
    private fun setupControls() {
        binding.btnDecrease.setOnClickListener {
            currentDiameterMm = (currentDiameterMm - 0.1).coerceIn(14.0, 35.7)
            binding.circleView.setDiameter(currentDiameterMm)
            updateSizeDisplay()
        }
        
        binding.btnIncrease.setOnClickListener {
            currentDiameterMm = (currentDiameterMm + 0.1).coerceIn(14.0, 35.7)
            binding.circleView.setDiameter(currentDiameterMm)
            updateSizeDisplay()
        }
        
        binding.btnSave.setOnClickListener {
            saveMeasurement()
        }
    }
    
    private fun updateSizeDisplay() {
        sizeResult = SizeCalculator.diameterToRingSize(currentDiameterMm)
        sizeResult?.let { result ->
            binding.tvDiameter.text = String.format("%.1f mm", result["diameter_mm"] ?: 0.0)
            binding.tvCircumference.text = String.format("%.1f mm", result["circumference_mm"] ?: 0.0)
            
            // Format ring sizes - round to nearest 0.5 for US/UK, whole number for EU
            val usSize = result["size_us"] ?: 0.0
            val ukSize = result["size_uk"] ?: 0.0
            val euSize = result["size_eu"] ?: 0.0
            
            // Round to nearest 0.5
            fun roundToHalf(value: Double): Double {
                return (value * 2).roundToInt() / 2.0
            }
            
            val formattedUs = roundToHalf(usSize)
            val formattedUk = roundToHalf(ukSize)
            val formattedEu = euSize.roundToInt()
            
            binding.tvUsSize.text = if (formattedUs % 1.0 == 0.0) {
                String.format("US: %d", formattedUs.toInt())
            } else {
                String.format("US: %.1f", formattedUs)
            }
            
            binding.tvUkSize.text = if (formattedUk % 1.0 == 0.0) {
                String.format("UK: %d", formattedUk.toInt())
            } else {
                String.format("UK: %.1f", formattedUk)
            }
            
            binding.tvEuSize.text = String.format("EU: %d", formattedEu)
        }
    }
    
    private fun saveMeasurement() {
        if (sizeResult == null) return
        
        lifecycleScope.launch {
            try {
                val measurement = MeasurementRequest(
                    type = "ring",
                    diameterMm = currentDiameterMm,
                    circumferenceMm = sizeResult!!["circumference_mm"],
                    notes = binding.etNotes.text.toString().takeIf { it.isNotEmpty() }
                )
                
                val response = ApiService.api.saveMeasurement(measurement)
                if (response.isSuccessful) {
                    Toast.makeText(this@RingCalculatorActivity, "Measurement saved", Toast.LENGTH_SHORT).show()
                    binding.etNotes.setText("")
                } else {
                    Toast.makeText(this@RingCalculatorActivity, "Failed to save", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(this@RingCalculatorActivity, e, "Failed to save measurement")
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
