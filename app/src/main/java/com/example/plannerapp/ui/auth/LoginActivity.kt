package com.example.plannerapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.example.plannerapp.databinding.ActivityLoginBinding
import com.example.plannerapp.ui.SimpleBaseActivity
import com.example.plannerapp.ui.notes.NotesListActivity
import com.example.plannerapp.data.models.LoginRequest
import com.example.plannerapp.data.repository.AuthRepository
import com.example.plannerapp.utils.Prefs
import kotlinx.coroutines.launch

class LoginActivity : SimpleBaseActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val authRepository = AuthRepository()
    private val TAG = "LoginActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d(TAG, "LoginActivity created")

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            Log.d(TAG, "Login button clicked")
            login()
        }

        binding.tvRegister.setOnClickListener {
            Log.d(TAG, "Register text clicked")
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        Log.d(TAG, "Attempting login with email: $email")

        if (email.isEmpty() || password.isEmpty()) {
            showToast("Заполните все поля")
            Log.w(TAG, "Empty email or password")
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                Log.d(TAG, "Starting login coroutine")
                val result = authRepository.login(LoginRequest(email, password))
                Log.d(TAG, "Login result received: ${result.javaClass.simpleName}")

                when (result) {
                    is com.example.plannerapp.data.models.Result.Success -> {
                        Log.d(TAG, "Login successful, saving auth data")
                        Log.d(TAG, "Token: ${result.data.token.take(10)}...")
                        Log.d(TAG, "User ID: ${result.data.id}")

                        Prefs.saveAuthData(result.data.token, result.data)
                        Log.d(TAG, "Auth data saved to Prefs")

                        showToast("Вход выполнен успешно")
                        Log.d(TAG, "Toast shown, starting NotesListActivity")

                        val intent = Intent(this@LoginActivity, NotesListActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                        Log.d(TAG, "NotesListActivity started")
                        finish()
                    }
                    is com.example.plannerapp.data.models.Result.Error -> {
                        Log.e(TAG, "Login failed: ${result.exception.message}", result.exception)
                        showToast("Ошибка: ${result.exception.message}")
                    }
                    else -> {
                        Log.w(TAG, "Unexpected result type")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception during login process", e)
                showToast("Ошибка приложения: ${e.message}")
            } finally {
                Log.d(TAG, "Login process completed")
                binding.progressBar.visibility = android.view.View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }
}