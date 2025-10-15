package com.example.plannerapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.plannerapp.R
import com.example.plannerapp.databinding.ActivityBaseBinding
import com.example.plannerapp.ui.admin.AdminActivity
import com.example.plannerapp.ui.auth.LoginActivity
import com.example.plannerapp.ui.calendar.CalendarActivity
import com.example.plannerapp.ui.habits.HabitsListActivity
import com.example.plannerapp.ui.notes.NotesListActivity
import com.example.plannerapp.utils.Prefs

abstract class BaseActivity : AppCompatActivity() {
    protected lateinit var baseBinding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isLoginActivity = this::class.java.simpleName == "LoginActivity"
        if (!isLoginActivity && !Prefs.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        baseBinding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(baseBinding.root)

        setupToolbar()
        setupDrawer()
    }

    private fun setupToolbar() {
        setSupportActionBar(baseBinding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        when (this) {
            is NotesListActivity -> supportActionBar?.title = "Мои заметки"
            is HabitsListActivity -> supportActionBar?.title = "Мои привычки"
            is CalendarActivity -> supportActionBar?.title = "Календарь"
            is AdminActivity -> supportActionBar?.title = "Админ-панель"
        }
    }

    private fun setupDrawer() {
        baseBinding.navView.getHeaderView(0).findViewById<android.widget.TextView>(R.id.tvUserEmail).text = Prefs.getUserEmail()
        baseBinding.navView.getHeaderView(0).findViewById<android.widget.TextView>(R.id.tvUserRole).text = Prefs.getUserRole()

        baseBinding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_notes -> {
                    if (this !is NotesListActivity) {
                        startActivity(Intent(this, NotesListActivity::class.java))
                        if (this !is NotesListActivity) finish()
                    }
                    baseBinding.drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_habits -> {
                    if (this !is HabitsListActivity) {
                        startActivity(Intent(this, HabitsListActivity::class.java))
                        if (this !is HabitsListActivity) finish()
                    }
                    baseBinding.drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_calendar -> {
                    if (this !is CalendarActivity) {
                        startActivity(Intent(this, CalendarActivity::class.java))
                        if (this !is CalendarActivity) finish()
                    }
                    baseBinding.drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_admin -> {
                    if (Prefs.getUserRole() == "Admin") {
                        startActivity(Intent(this, AdminActivity::class.java))
                    } else {
                        showToast("Доступ запрещен")
                    }
                    baseBinding.drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_logout -> {
                    logout()
                    baseBinding.drawerLayout.closeDrawers()
                    true
                }
                else -> false
            }
        }

        baseBinding.toolbar.setNavigationOnClickListener {
            baseBinding.drawerLayout.openDrawer(baseBinding.navView)
        }

        val adminItem = baseBinding.navView.menu.findItem(R.id.nav_admin)
        adminItem?.isVisible = Prefs.getUserRole() == "Admin"
    }

    protected fun logout() {
        Prefs.clearAuthData()
        showToast("Выход выполнен")
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    protected fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                if (this is NotesListActivity) {
                    baseBinding.drawerLayout.openDrawer(baseBinding.navView)
                } else {
                    onBackPressed()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}