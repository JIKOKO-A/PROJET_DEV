package com.ringsizer.app.ui.ring

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/**
 * Circle view matching Moon Magic's ring sizer interface
 * Uses credit card calibration (85.6mm) for device-independent sizing
 */
class MeasurementCircleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private var diameterMm: Double = 18.0 // Internal diameter (matching Moon Magic)
    private var referenceSizePx: Float = 0f
    private var referenceSizeMm: Float = 85.6f // Credit card width (standard)
    
    // Circle outline paint - thin, visible line matching Moon Magic style
    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF000000.toInt() // Black outline like Moon Magic
        style = Paint.Style.STROKE
        strokeWidth = 2f // Thin line
    }
    
    // Center dot paint - small dot for adjustment
    private val centerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2196F3.toInt() // Blue dot for adjustment point
        style = Paint.Style.FILL
    }
    
    // Reference line paint (credit card calibration line at top)
    private val referenceLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFCCCCCC.toInt() // Light gray
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    
    // Reference outline paint (outline around credit card area)
    private val referenceOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF999999.toInt() // Medium gray
        style = Paint.Style.STROKE
        strokeWidth = 2f
        pathEffect = android.graphics.DashPathEffect(floatArrayOf(8f, 4f), 0f)
    }
    
    fun setDiameter(diameterMm: Double) {
        // Support full range: US sizes 3-30 (14.0mm to 35.7mm diameter)
        this.diameterMm = diameterMm.coerceIn(14.0, 35.7)
        invalidate()
    }
    
    fun setReferenceSize(referencePx: Float, referenceMm: Float) {
        this.referenceSizePx = referencePx
        this.referenceSizeMm = referenceMm
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val centerX = width / 2f
        val centerY = height / 2f
        
        // Calculate pixels per mm using credit card calibration
        val mmPerPx = if (referenceSizePx > 0) {
            referenceSizeMm / referenceSizePx
        } else {
            // Fallback: assume default calibration
            resources.displayMetrics.density * 0.264583f // mm per pixel approximation
        }
        
        // Draw reference area at top (for credit card calibration)
        val refAreaTop = 30f
        val refAreaHeight = 60f
        val refLineY = refAreaTop + refAreaHeight / 2
        
        if (referenceSizePx > 0) {
            // Draw reference outline (credit card area)
            val refLeft = centerX - referenceSizePx / 2 - 5f
            val refRight = centerX + referenceSizePx / 2 + 5f
            val refTop = refAreaTop
            val refBottom = refAreaTop + refAreaHeight
            
            canvas.drawRect(refLeft, refTop, refRight, refBottom, referenceOutlinePaint)
            
            // Draw reference line (credit card width indicator)
            canvas.drawLine(
                centerX - referenceSizePx / 2,
                refLineY,
                centerX + referenceSizePx / 2,
                refLineY,
                referenceLinePaint
            )
        }
        
        // Calculate circle radius in pixels (internal diameter)
        val radiusPx = (diameterMm / 2.0 / mmPerPx).toFloat()
        
        // Ensure circle fits on screen - if too large, scale it down visually but keep accurate measurement
        val maxRadius = kotlin.math.min(width, height) / 2f - 50f // Leave margin
        val displayRadius = if (radiusPx > maxRadius) maxRadius else radiusPx
        val scaleFactor = if (radiusPx > maxRadius) maxRadius / radiusPx else 1f
        
        // Draw circle outline (matching Moon Magic style - thin black line)
        // Use actual radius for accuracy, but ensure it's visible
        val actualRadius = if (radiusPx > maxRadius) {
            // For very large sizes, show scaled version but indicate it's scaled
            maxRadius
        } else {
            radiusPx
        }
        
        canvas.drawCircle(centerX, centerY, actualRadius, circlePaint)
        
        // Draw center adjustment dot (small blue dot for dragging)
        canvas.drawCircle(centerX, centerY, 6f, centerDotPaint)
        
        // Draw measurement text below circle
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF333333.toInt()
            textSize = 20f
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        
        val textY = centerY + actualRadius + 35f
        
        // Show scale indicator if circle is scaled down
        val displayText = if (radiusPx > maxRadius) {
            String.format("%.1f mm (scaled)", diameterMm)
        } else {
            String.format("%.1f mm", diameterMm)
        }
        
        canvas.drawText(
            displayText,
            centerX,
            textY,
            textPaint
        )
        
        // Draw size indicator if circle is very large
        if (radiusPx > maxRadius) {
            val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFF9800.toInt()
                textSize = 14f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "Large size - measurement accurate",
                centerX,
                textY + 25f,
                indicatorPaint
            )
        }
    }
}

