package com.ringsizer.app.util

import android.content.Context
import android.widget.Toast
import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.HttpException
import java.io.IOException

object ErrorHandler {
    
    fun handleError(context: Context?, throwable: Throwable, defaultMessage: String = "An error occurred") {
        if (context == null) {
            throwable.printStackTrace()
            return
        }
        
        try {
            val message = when (throwable) {
                is HttpException -> {
                    try {
                        val errorBody = throwable.response()?.errorBody()?.string()
                        if (errorBody != null) {
                            val errorJson = Gson().fromJson(errorBody, JsonObject::class.java)
                            errorJson.get("message")?.asString ?: errorJson.get("error")?.asString ?: defaultMessage
                        } else {
                            when (throwable.code()) {
                                401 -> "Unauthorized. Please login again."
                                403 -> "Access denied."
                                404 -> "Resource not found."
                                500 -> "Server error. Please try again later."
                                else -> defaultMessage
                            }
                        }
                    } catch (e: Exception) {
                        when (throwable.code()) {
                            401 -> "Unauthorized. Please login again."
                            403 -> "Access denied."
                            404 -> "Resource not found."
                            500 -> "Server error. Please try again later."
                            else -> defaultMessage
                        }
                    }
                }
                is IOException -> "Network error. Please check your connection."
                else -> throwable.message ?: defaultMessage
            }
            
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            // If showing toast fails, just print stack trace
            throwable.printStackTrace()
        }
    }
}

