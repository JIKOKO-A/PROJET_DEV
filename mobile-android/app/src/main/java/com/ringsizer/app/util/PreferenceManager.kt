package com.ringsizer.app.util

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.ringsizer.app.data.model.User

class PreferenceManager(context: Context) {
    
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("ring_sizer_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER = "user"
        private const val KEY_CURRENCY = "selected_currency"
    }
    
    fun saveCurrency(currency: String) {
        prefs.edit().putString(KEY_CURRENCY, currency).apply()
    }
    
    fun getCurrency(): String {
        return prefs.getString(KEY_CURRENCY, "MAD") ?: "MAD"
    }
    
    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }
    
    fun getAuthToken(): String? {
        return prefs.getString(KEY_AUTH_TOKEN, null)
    }
    
    fun saveUser(user: User) {
        val userJson = gson.toJson(user)
        prefs.edit().putString(KEY_USER, userJson).apply()
    }
    
    fun getUser(): User? {
        val userJson = prefs.getString(KEY_USER, null)
        return userJson?.let { gson.fromJson(it, User::class.java) }
    }
    
    fun clearAuth() {
        prefs.edit().remove(KEY_AUTH_TOKEN).remove(KEY_USER).apply()
    }
}

