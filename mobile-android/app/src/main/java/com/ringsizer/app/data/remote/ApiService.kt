package com.ringsizer.app.data.remote

import com.google.gson.GsonBuilder
import com.ringsizer.app.BuildConfig
import com.ringsizer.app.data.model.GoldPricesResponseDeserializer
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiService {
    
    private var authToken: String? = null
    
    fun setAuthToken(token: String?) {
        authToken = token
    }
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
            
            authToken?.let {
                requestBuilder.addHeader("Authorization", "Bearer $it")
            }
            
            chain.proceed(requestBuilder.build())
        }
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val gson = GsonBuilder()
        .registerTypeAdapter(
            com.ringsizer.app.data.model.GoldPricesResponse::class.java,
            GoldPricesResponseDeserializer()
        )
        .create()
    
    private val retrofit: Retrofit by lazy {
        try {
            Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to a basic Retrofit instance
            Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8000/api/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
    }
    
    val api: RingSizerApi by lazy {
        retrofit.create(RingSizerApi::class.java)
    }
}

