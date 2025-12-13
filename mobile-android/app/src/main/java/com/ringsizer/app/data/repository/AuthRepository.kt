package com.ringsizer.app.data.repository

import com.ringsizer.app.data.model.*
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.util.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val apiService: ApiService,
    private val preferenceManager: PreferenceManager
) {
    
    suspend fun register(name: String, email: String, password: String): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.api.register(
                    RegisterRequest(name, email, password, password)
                )
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    authResponse.token?.let { token ->
                        preferenceManager.saveAuthToken(token)
                        ApiService.setAuthToken(token)
                    }
                    authResponse.user?.let { user ->
                        preferenceManager.saveUser(user)
                    }
                    Result.success(authResponse)
                } else {
                    // Try to parse error message from response
                    val errorMessage = try {
                        val errorBody = response.errorBody()
                        if (errorBody != null) {
                            val errorString = errorBody.string()
                            if (errorString.isNotEmpty()) {
                                try {
                                    // Try to extract error message from JSON
                                    val json = org.json.JSONObject(errorString)
                                    json.optJSONObject("errors")?.let { errors ->
                                        errors.keys().asSequence().firstOrNull()?.let { key ->
                                            errors.getJSONArray(key)?.getString(0)
                                        }
                                    } ?: json.optString("message", "Registration failed: ${response.code()}")
                                } catch (e: org.json.JSONException) {
                                    // If not JSON, return the raw error string or default message
                                    if (errorString.length > 200) {
                                        "Registration failed: ${response.code()}"
                                    } else {
                                        errorString
                                    }
                                }
                            } else {
                                "Registration failed: ${response.code()}"
                            }
                        } else {
                            "Registration failed: ${response.code()}"
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("AuthRepository", "Error parsing error body", e)
                        "Registration failed: ${response.code()}"
                    }
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Registration error", e)
                Result.failure(e)
            }
        }
    }
    
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.api.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    authResponse.token?.let { token ->
                        preferenceManager.saveAuthToken(token)
                        ApiService.setAuthToken(token)
                    }
                    authResponse.user?.let { user ->
                        preferenceManager.saveUser(user)
                    }
                    Result.success(authResponse)
                } else {
                    Result.failure(Exception("Login failed"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun logout(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = preferenceManager.getAuthToken()
                if (token != null) {
                    apiService.api.logout()
                }
                preferenceManager.clearAuth()
                ApiService.setAuthToken(null)
                Result.success(Unit)
            } catch (e: Exception) {
                preferenceManager.clearAuth()
                Result.failure(e)
            }
        }
    }
    
    fun getCurrentUser(): User? = preferenceManager.getUser()
    fun isLoggedIn(): Boolean = preferenceManager.getAuthToken() != null
}

