package com.example.plannerapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.plannerapp.ui.auth.LoginActivity
import com.example.plannerapp.utils.Prefs

abstract class SimpleBaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isLoginActivity = this::class.java.simpleName == "LoginActivity"||
                this::class.java.simpleName == "RegisterActivity"
        if (!isLoginActivity && !Prefs.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
    }

    protected fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}