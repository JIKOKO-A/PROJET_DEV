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
                    Result.success(authResponse)
                } else {
                    Result.failure(Exception("Registration failed"))
                }
            } catch (e: Exception) {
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

