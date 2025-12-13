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
            android.util.Log.d("ImageExtensions", "Image URL is null or empty")
            setImageResource(R.drawable.ic_launcher_background)
            return
        }
        
        android.util.Log.d("ImageExtensions", "Loading image: $imageUrl")
        
        try {
            val finalUrl = normalizeImageUrl(imageUrl)
            android.util.Log.d("ImageExtensions", "Final URL after normalization: $finalUrl")
            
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
                        listener(
                            onStart = { android.util.Log.d("ImageExtensions", "Loading started: $finalUrl") },
                            onSuccess = { _, _ -> android.util.Log.d("ImageExtensions", "Loading success: $finalUrl") },
                            onError = { _, result -> android.util.Log.e("ImageExtensions", "Loading error: $finalUrl", result.throwable) }
                        )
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
            android.util.Log.e("ImageExtensions", "Error loading image: $imageUrl", e)
            setImageResource(R.drawable.ic_launcher_background)
        }
    }
    
    /**
     * Normalize image URL - convert relative paths to absolute URLs
     * and replace localhost/127.0.0.1 with emulator-compatible address
     */
    private fun normalizeImageUrl(imageUrl: String): String {
        var normalized = imageUrl
        
        // Handle relative storage paths
        if (normalized.startsWith("/storage/") && !normalized.startsWith("http")) {
            val baseUrl = BuildConfig.API_BASE_URL.replace("/api", "")
            normalized = "$baseUrl$normalized"
        }
        
        // Replace localhost/127.0.0.1 with emulator-compatible address (10.0.2.2)
        // This is needed because Android emulator can't access localhost directly
        normalized = normalized.replace("http://localhost:", "http://10.0.2.2:")
            .replace("http://127.0.0.1:", "http://10.0.2.2:")
            .replace("https://localhost:", "http://10.0.2.2:")
            .replace("https://127.0.0.1:", "http://10.0.2.2:")
        
        // Also handle URLs that might have been generated with APP_URL from .env
        // Replace any localhost or 127.0.0.1 in the URL
        if (normalized.contains("localhost") || normalized.contains("127.0.0.1")) {
            normalized = normalized.replace(Regex("(http[s]?://)(localhost|127\\.0\\.0\\.1)(:\\d+)"), "http://10.0.2.2$3")
        }
        
        android.util.Log.d("ImageExtensions", "Normalized URL: $imageUrl -> $normalized")
        
        return normalized
    }
}

