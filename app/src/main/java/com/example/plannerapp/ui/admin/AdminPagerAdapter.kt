package com.example.plannerapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.plannerapp.databinding.FragmentAllNotesBinding
import com.example.plannerapp.databinding.FragmentStatsBinding
import com.example.plannerapp.databinding.FragmentUsersBinding
import com.example.plannerapp.utils.showToast


class AdminPagerAdapter(fragmentActivity: FragmentActivity) : androidx.viewpager2.adapter.FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> UsersFragment()
            1 -> AllNotesFragment()
            else -> StatsFragment()
        }
    }
}

class UsersFragment : Fragment() {
    private val viewModel: AdminViewModel by viewModels()
    private var _binding: FragmentUsersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadUsers()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.usersResult.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    val adapter = UsersAdapter(result.data) { user, action ->
                        when (action) {
                            "change_role" -> showChangeRoleDialog(user)
                            "delete" -> showDeleteUserDialog(user)
                        }
                    }
                    binding.recyclerView.adapter = adapter
                    binding.progressBar.visibility = View.GONE
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка загрузки: ${result.exception.message}")
                    binding.progressBar.visibility = View.GONE
                }
                is com.example.plannerapp.data.models.Result.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
            }
        }

        viewModel.loadUsers()
    }

    private fun showChangeRoleDialog(user: com.example.plannerapp.data.models.User) {
        val roles = arrayOf("User", "Admin")
        val currentRoleIndex = roles.indexOf(user.role)

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Изменить роль пользователя")
            .setSingleChoiceItems(roles, currentRoleIndex) { dialog, which ->
                val newRole = roles[which]
                if (newRole != user.role) {
                    viewModel.updateUserRole(user.id, newRole)
                    dialog.dismiss()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()

        viewModel.updateRoleResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    showToast("Роль обновлена")
                    viewModel.loadUsers()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка: ${result.exception.message}")
                }
                else -> {}
            }
        }
    }

    private fun showDeleteUserDialog(user: com.example.plannerapp.data.models.User) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Удалить пользователя")
            .setMessage("Вы уверены, что хотите удалить пользователя ${user.email}?")
            .setPositiveButton("Удалить") { _, _ ->
                viewModel.deleteUser(user.id)
            }
            .setNegativeButton("Отмена", null)
            .show()

        viewModel.deleteUserResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    showToast("Пользователь удален")
                    viewModel.loadUsers()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка: ${result.exception.message}")
                }
                else -> {}
            }
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class AllNotesFragment : Fragment() {
    private val viewModel: AdminViewModel by viewModels()
    private var _binding: FragmentAllNotesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAllNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadAllNotes()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.notesResult.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    val adapter = AllNotesAdapter(result.data)
                    binding.recyclerView.adapter = adapter
                    binding.progressBar.visibility = View.GONE
                    binding.emptyText.visibility = if (result.data.isEmpty()) View.VISIBLE else View.GONE
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка загрузки: ${result.exception.message}")
                    binding.progressBar.visibility = View.GONE
                    binding.emptyText.visibility = View.VISIBLE
                }
                is com.example.plannerapp.data.models.Result.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.emptyText.visibility = View.GONE
                }
            }
        }

        viewModel.loadAllNotes()
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class StatsFragment : Fragment() {
    private val viewModel: AdminViewModel by viewModels()
    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadStats()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.statsResult.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    binding.totalUsers.text = "Всего пользователей: ${result.data.totalUsers}"
                    binding.totalNotes.text = "Всего заметок: ${result.data.totalNotes}"

                    val adapter = StatsAdapter(result.data.users)
                    binding.recyclerView.adapter = adapter
                    binding.progressBar.visibility = View.GONE
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка загрузки: ${result.exception.message}")
                    binding.progressBar.visibility = View.GONE
                }
                is com.example.plannerapp.data.models.Result.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
            }
        }

        viewModel.loadStats()
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class UsersAdapter(
    private val users: List<com.example.plannerapp.data.models.User>,
    private val onAction: (com.example.plannerapp.data.models.User, String) -> Unit
) : RecyclerView.Adapter<UsersAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val email: TextView = view.findViewById(android.R.id.text1)
        val role: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.email.text = user.email
        holder.role.text = "Роль: ${user.role} | Заметок: ${user.notesCount} | Привычек: ${user.habitsCount}"

        holder.itemView.setOnClickListener {
            android.app.AlertDialog.Builder(holder.itemView.context)
                .setTitle("Действия с пользователем")
                .setItems(arrayOf("Изменить роль", "Удалить")) { _, which ->
                    when (which) {
                        0 -> onAction(user, "change_role")
                        1 -> onAction(user, "delete")
                    }
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    override fun getItemCount() = users.size
}

class AllNotesAdapter(private val notes: List<com.example.plannerapp.data.models.Note>) : RecyclerView.Adapter<AllNotesAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(android.R.id.text1)
        val details: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val note = notes[position]
        holder.title.text = note.title
        holder.details.text = "Автор: ${note.creatorEmail} | Дата: ${note.formattedDate} | Важность: ${note.importanceText}"

        holder.itemView.setOnClickListener {
            android.app.AlertDialog.Builder(holder.itemView.context)
                .setTitle(note.title)
                .setMessage("${note.content}\n\nАвтор: ${note.creatorEmail}\nДата: ${note.formattedDate}\nВажность: ${note.importanceText}")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    override fun getItemCount() = notes.size
}

class StatsAdapter(private val userStats: List<com.example.plannerapp.data.models.UserStats>) : RecyclerView.Adapter<StatsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val email: TextView = view.findViewById(android.R.id.text1)
        val stats: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stats = userStats[position]
        holder.email.text = stats.email
        holder.stats.text = "Заметок: ${stats.notesCount} | Привычек: ${stats.habitsCount}"
    }

    override fun getItemCount() = userStats.size
}