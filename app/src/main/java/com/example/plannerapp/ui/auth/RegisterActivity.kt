package com.example.plannerapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import com.example.plannerapp.databinding.ActivityRegisterBinding
import com.example.plannerapp.ui.SimpleBaseActivity
import com.example.plannerapp.ui.notes.NotesListActivity
import com.example.plannerapp.utils.Prefs


class RegisterActivity : SimpleBaseActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()
    private val TAG = "RegisterActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d(TAG, "RegisterActivity created")
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            Log.d(TAG, "Register button clicked")
            register()
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.registerResult.observe(this) { result ->
            binding.progressBar.visibility = android.view.View.GONE
            binding.btnRegister.isEnabled = true

            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    Prefs.saveAuthData(result.data.token, result.data)
                    showToast("Регистрация успешна")
                    startActivity(Intent(this, NotesListActivity::class.java))
                    finish()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка: ${result.exception.message}")
                }
                else -> {}
            }
        }
    }

    private fun register() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showToast("Заполните все поля")
            return
        }

        if (password != confirmPassword) {
            showToast("Пароли не совпадают")
            return
        }

        if (password.length < 6) {
            showToast("Пароль должен содержать минимум 6 символов")
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnRegister.isEnabled = false

        viewModel.register(email, password, confirmPassword)
    }
}