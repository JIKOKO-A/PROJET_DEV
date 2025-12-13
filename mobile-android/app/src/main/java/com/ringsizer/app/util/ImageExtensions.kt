package com.ringsizer.app.util

import android.net.Uri
import android.widget.ImageView
import coil.load
import com.ringsizer.app.BuildConfig
import com.ringsizer.app.R

/**
 * Extension functions for loading images with Coil
 */
object ImageExtensions {
    
    /**
     * Load an image into an ImageView, handling various formats:
     * - HTTP/HTTPS URLs
     * - Content URIs (from gallery)
     * - File paths
     * - Base64 data URIs
     * - Relative storage paths
     */
    fun ImageView.loadProductImage(imageUrl: String?) {
        if (imageUrl.isNullOrEmpty()) {
            setImageResource(R.drawable.ic_launcher_background)
            return
        }
        
        try {
            val finalUrl = normalizeImageUrl(imageUrl)
            
            when {
                finalUrl.startsWith("content://") -> {
                    // Content URI from gallery picker
                    load(Uri.parse(finalUrl)) {
                        placeholder(R.drawable.ic_launcher_background)
                        error(R.drawable.ic_launcher_background)
                        crossfade(true)
                    }
                }
                finalUrl.startsWith("http://") || finalUrl.startsWith("https://") -> {
                    // Full URL
                    load(finalUrl) {
                        placeholder(R.drawable.ic_launcher_background)
                        error(R.drawable.ic_launcher_background)
                        crossfade(true)
                    }
                }
                finalUrl.startsWith("data:image/") -> {
                    // Base64 data URI
                    try {
                        val base64Data = finalUrl.substring(finalUrl.indexOf(",") + 1)
                        val imageBytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                        val bitmap = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        setImageBitmap(bitmap)
                    } catch (e: Exception) {
                        setImageResource(R.drawable.ic_launcher_background)
                    }
                }
                else -> {
                    // Try loading as URL anyway
                    load(finalUrl) {
                        placeholder(R.drawable.ic_launcher_background)
                        error(R.drawable.ic_launcher_background)
                        crossfade(true)
                    }
                }
            }
        } catch (e: Exception) {
            setImageResource(R.drawable.ic_launcher_background)
        }
    }
    
    /**
     * Normalize image URL - convert relative paths to absolute URLs
     */
    private fun normalizeImageUrl(imageUrl: String): String {
        return if (imageUrl.startsWith("/storage/") && !imageUrl.startsWith("http")) {
            val baseUrl = BuildConfig.API_BASE_URL.replace("/api", "")
            "$baseUrl$imageUrl"
        } else {
            imageUrl
        }
    }
}

