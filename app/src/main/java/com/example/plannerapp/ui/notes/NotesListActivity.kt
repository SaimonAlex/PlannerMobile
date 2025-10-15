package com.example.plannerapp.ui.notes

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.plannerapp.databinding.ActivityNotesListBinding
import com.example.plannerapp.ui.BaseActivity
import com.example.plannerapp.data.repository.NoteRepository
import com.example.plannerapp.utils.Prefs
import kotlinx.coroutines.launch

class NotesListActivity : BaseActivity() {
    private lateinit var notesBinding: ActivityNotesListBinding
    private val noteRepository = NoteRepository()
    private lateinit var notesAdapter: NotesAdapter
    private val TAG = "NotesListActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        notesBinding = ActivityNotesListBinding.inflate(layoutInflater)
        baseBinding.contentContainer.removeAllViews()
        baseBinding.contentContainer.addView(notesBinding.root)

        Log.d(TAG, "NotesListActivity created")
        Log.d(TAG, "User: ${Prefs.getUserEmail()}, Token exists: ${Prefs.getToken().isNotEmpty()}")

        setupUI()
        setupClickListeners()

        if (Prefs.getToken().isEmpty()) {
            Log.e(TAG, "No token found, redirecting to login")
            showToast("Требуется авторизация")
            redirectToLogin()
            return
        }

        loadNotes()
    }

    private fun setupUI() {
        notesBinding.tvWelcome.text = "Добро пожаловать, ${Prefs.getUserEmail()}!"

        notesAdapter = NotesAdapter(emptyList()) { note ->
            showNoteDetails(note)
        }

        notesBinding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@NotesListActivity)
            adapter = notesAdapter
        }

        notesBinding.swipeRefreshLayout.setOnRefreshListener {
            loadNotes()
        }
    }

    private fun setupClickListeners() {
        notesBinding.fabAddNote.setOnClickListener {
            Log.d(TAG, "Add note clicked")
            val intent = Intent(this, CreateNoteActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadNotes() {
        Log.d(TAG, "Loading notes...")
        notesBinding.progressBar.visibility = android.view.View.VISIBLE
        notesBinding.tvEmpty.visibility = android.view.View.GONE

        lifecycleScope.launch {
            try {
                val result = noteRepository.getNotes()
                Log.d(TAG, "Notes loaded: ${result.javaClass.simpleName}")

                when (result) {
                    is com.example.plannerapp.data.models.Result.Success -> {
                        Log.d(TAG, "Notes loaded successfully: ${result.data.size} items")
                        notesAdapter.updateList(result.data)

                        if (result.data.isEmpty()) {
                            notesBinding.tvEmpty.visibility = android.view.View.VISIBLE
                            notesBinding.tvEmpty.text = "Заметок пока нет"
                        } else {
                            notesBinding.tvEmpty.visibility = android.view.View.GONE
                        }
                    }
                    is com.example.plannerapp.data.models.Result.Error -> {
                        Log.e(TAG, "Error loading notes: ${result.exception.message}")

                        when {
                            result.exception.message?.contains("401") == true -> {
                                showToast("Сессия истекла. Войдите снова.")
                                redirectToLogin()
                            }
                            result.exception.message?.contains("сети") == true -> {
                                showToast("Проверьте подключение к интернету")
                                notesBinding.tvEmpty.visibility = android.view.View.VISIBLE
                                notesBinding.tvEmpty.text = "Нет подключения к сети"
                            }
                            else -> {
                                showToast("Ошибка загрузки: ${result.exception.message}")
                                notesBinding.tvEmpty.visibility = android.view.View.VISIBLE
                                notesBinding.tvEmpty.text = "Ошибка загрузки"
                            }
                        }
                    }
                    else -> {
                        Log.w(TAG, "Unexpected result type")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception during notes loading", e)
                showToast("Ошибка приложения: ${e.message}")
                notesBinding.tvEmpty.visibility = android.view.View.VISIBLE
                notesBinding.tvEmpty.text = "Ошибка приложения"
            } finally {
                notesBinding.progressBar.visibility = android.view.View.GONE
                notesBinding.swipeRefreshLayout.isRefreshing = false
                Log.d(TAG, "Notes loading completed")
            }
        }
    }

    private fun showNoteDetails(note: com.example.plannerapp.data.models.Note) {
        android.app.AlertDialog.Builder(this)
            .setTitle(note.title)
            .setMessage("${note.content}\n\nДата: ${note.formattedDate}\nВажность: ${note.importanceText}")
            .setPositiveButton("Закрыть", null)
            .setNeutralButton("Редактировать") { _, _ ->
                val intent = Intent(this, CreateNoteActivity::class.java)
                intent.putExtra("NOTE_ID", note.id)
                startActivity(intent)
            }
            .setNegativeButton("Удалить") { _, _ ->
                deleteNote(note.id)
            }
            .show()
    }

    private fun deleteNote(noteId: Int) {
        lifecycleScope.launch {
            try {
                val result = noteRepository.deleteNote(noteId)
                when (result) {
                    is com.example.plannerapp.data.models.Result.Success -> {
                        showToast("Заметка удалена")
                        loadNotes()
                    }
                    is com.example.plannerapp.data.models.Result.Error -> {
                        showToast("Ошибка удаления: ${result.exception.message}")
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                showToast("Ошибка: ${e.message}")
            }
        }
    }

    private fun redirectToLogin() {
        Prefs.clearAuthData()
        val intent = Intent(this, com.example.plannerapp.ui.auth.LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "NotesListActivity resumed")
        loadNotes()
    }
}