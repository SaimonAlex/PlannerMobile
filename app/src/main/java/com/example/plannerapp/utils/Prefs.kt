package com.example.plannerapp.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.plannerapp.data.models.AuthResponse
import com.example.plannerapp.MainActivity


object Prefs {
    private const val TAG = "Prefs"
    private const val PREFS_NAME = "planner_app_prefs"
    private const val KEY_TOKEN = "auth_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_ROLE = "user_role"

    private val prefs: SharedPreferences by lazy {
        MainActivity.appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveAuthData(token: String, user: AuthResponse) {
        try {
            prefs.edit().apply {
                putString(KEY_TOKEN, token)
                putInt(KEY_USER_ID, user.id)
                putString(KEY_USER_EMAIL, user.email)
                putString(KEY_USER_ROLE, user.role)
                apply()
            }
            Log.d(TAG, "Auth data saved for user: ${user.email}")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving auth data", e)
        }
    }

    fun getToken(): String {
        return try {
            prefs.getString(KEY_TOKEN, "") ?: ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting token", e)
            ""
        }
    }

    fun getUserId(): Int {
        return try {
            prefs.getInt(KEY_USER_ID, -1)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user ID", e)
            -1
        }
    }

    fun getUserEmail(): String {
        return try {
            prefs.getString(KEY_USER_EMAIL, "") ?: ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user email", e)
            ""
        }
    }

    fun getUserRole(): String {
        return try {
            prefs.getString(KEY_USER_ROLE, "User") ?: "User"
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user role", e)
            "User"
        }
    }

    fun clearAuthData() {
        try {
            prefs.edit().clear().apply()
            Log.d(TAG, "Auth data cleared")
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing auth data", e)
        }
    }

    fun isLoggedIn(): Boolean {
        return getToken().isNotEmpty()
    }
}