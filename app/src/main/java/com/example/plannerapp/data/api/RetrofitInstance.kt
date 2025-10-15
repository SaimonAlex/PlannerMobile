package com.example.plannerapp.data.api

import android.util.Log
import com.example.plannerapp.utils.Prefs
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {
    private const val TAG = "RetrofitInstance"

    private const val BASE_URL = "http://192.168.53.15:5197/"

    private val authInterceptor = object : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val originalRequest = chain.request()
            val token = Prefs.getToken()

            val requestBuilder = originalRequest.newBuilder()
                .header("Content-Type", "application/json")

            if (token.isNotEmpty()) {
                requestBuilder.header("Authorization", "Bearer $token")
                Log.d(TAG, "Adding token to request: ${token.take(10)}...")
            } else {
                Log.d(TAG, "No token available")
            }

            return chain.proceed(requestBuilder.build())
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        Log.d(TAG, "Initializing OkHttpClient")
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Log.d(TAG, "Initializing Retrofit with base URL: $BASE_URL")
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        Log.d(TAG, "Creating ApiService")
        retrofit.create(ApiService::class.java)
    }
}