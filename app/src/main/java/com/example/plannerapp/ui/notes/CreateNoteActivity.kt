package com.example.plannerapp.ui.notes

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import com.example.plannerapp.databinding.ActivityCreateNoteBinding
import com.example.plannerapp.ui.SimpleBaseActivity
import com.example.plannerapp.data.models.CreateNoteRequest
import com.example.plannerapp.data.models.UpdateNoteRequest
import com.example.plannerapp.utils.showToast
import java.text.SimpleDateFormat
import java.util.*

class CreateNoteActivity : SimpleBaseActivity() {
    private lateinit var binding: ActivityCreateNoteBinding
    private val viewModel: NotesViewModel by viewModels()
    private val TAG = "CreateNoteActivity"
    private var noteId: Int = -1
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        noteId = intent.getIntExtra("NOTE_ID", -1)
        isEditMode = noteId != -1

        setupToolbar()
        setupSpinner()
        setupClickListeners()
        observeViewModel()

        if (isEditMode) {

            loadNoteData()
        } else {

            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            binding.etNoteDate.setText(currentDate)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (isEditMode) "Редактировать заметку" else "Новая заметка"

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupSpinner() {
        val importanceLevels = arrayOf("Обычная", "Важная", "Срочная")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, importanceLevels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spImportance.adapter = adapter
        binding.spImportance.setSelection(0)
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            if (isEditMode) {
                updateNote()
            } else {
                createNote()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.noteResult.observe(this) { result ->
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    populateNoteData(result.data)
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка загрузки: ${result.exception.message}")
                    finish()
                }
                else -> {}
            }
        }

        viewModel.createResult.observe(this) { result ->
            binding.progressBar.visibility = android.view.View.GONE
            binding.btnSave.isEnabled = true

            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    showToast("Заметка создана")
                    finish()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка: ${result.exception.message}")
                }
                else -> {}
            }
        }

        viewModel.updateResult.observe(this) { result ->
            binding.progressBar.visibility = android.view.View.GONE
            binding.btnSave.isEnabled = true

            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    showToast("Заметка обновлена")
                    finish()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка: ${result.exception.message}")
                }
                else -> {}
            }
        }
    }

    private fun loadNoteData() {
        viewModel.loadNote(noteId)
    }

    private fun populateNoteData(note: com.example.plannerapp.data.models.Note) {
        binding.etTitle.setText(note.title)
        binding.etContent.setText(note.content)
        binding.etNoteDate.setText(note.noteDate)
        binding.spImportance.setSelection(note.importance - 1)
    }

    private fun createNote() {
        val title = binding.etTitle.text.toString().trim()
        val content = binding.etContent.text.toString().trim()
        val noteDate = binding.etNoteDate.text.toString().trim()
        val importance = binding.spImportance.selectedItemPosition + 1

        if (title.isEmpty()) {
            showToast("Введите заголовок")
            return
        }

        if (noteDate.isEmpty()) {
            showToast("Введите дату")
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnSave.isEnabled = false

        val request = CreateNoteRequest(title, content, noteDate, importance)
        viewModel.createNote(request)
    }

    private fun updateNote() {
        val title = binding.etTitle.text.toString().trim()
        val content = binding.etContent.text.toString().trim()
        val noteDate = binding.etNoteDate.text.toString().trim()
        val importance = binding.spImportance.selectedItemPosition + 1

        if (title.isEmpty()) {
            showToast("Введите заголовок")
            return
        }

        if (noteDate.isEmpty()) {
            showToast("Введите дату")
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnSave.isEnabled = false

        val request = UpdateNoteRequest(noteId, title, content, noteDate, importance)
        viewModel.updateNote(request)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}