package com.example.plannerapp.ui.admin

import android.os.Bundle
import androidx.activity.viewModels
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.example.plannerapp.databinding.ActivityAdminBinding
import com.example.plannerapp.ui.BaseActivity
import com.example.plannerapp.utils.Prefs

class AdminActivity : BaseActivity() {
    private lateinit var binding: ActivityAdminBinding
    private val viewModel: AdminViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (Prefs.getUserRole() != "Admin") {
            showToast("Доступ запрещен")
            finish()
            return
        }

        supportActionBar?.title = "Админ-панель"
        setupTabs()
    }

    private fun setupTabs() {
        val adapter = AdminPagerAdapter(this)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Пользователи"
                1 -> "Заметки"
                else -> "Статистика"
            }
        }.attach()
    }
}