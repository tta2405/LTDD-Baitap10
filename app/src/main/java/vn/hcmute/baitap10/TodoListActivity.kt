package vn.hcmute.baitap10

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class TodoListActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: TodoAdapter
    private var userId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        userId = Session.getUserId(this)
        if (userId == -1L) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_todo_list)
        db = AppDatabase.get(this)

        val rv = findViewById<RecyclerView>(R.id.rvTodos)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        adapter = TodoAdapter(
            items = emptyList(),
            onClick = { todo -> showEditDialog(todo) },
            onLongClick = { todo -> confirmDelete(todo) }
        )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnAdd.setOnClickListener { showAddDialog() }

        btnLogout.setOnClickListener {
            Session.clear(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        loadTodos()
    }

    private fun loadTodos() {
        lifecycleScope.launch {
            val list = db.todoDao().listByUser(userId)
            adapter.submit(list)
        }
    }

    private fun showAddDialog() {
        val input = EditText(this)
        input.hint = "Nhập công việc..."

        AlertDialog.Builder(this)
            .setTitle("Add Todo")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val title = input.text.toString().trim()
                if (title.isBlank()) {
                    Toast.makeText(this, "Không được để trống", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    db.todoDao().insert(TodoEntity(userId = userId, title = title))
                    loadTodos()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditDialog(todo: TodoEntity) {
        val input = EditText(this)
        input.setText(todo.title)

        AlertDialog.Builder(this)
            .setTitle("Edit Todo")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val newTitle = input.text.toString().trim()
                if (newTitle.isBlank()) {
                    Toast.makeText(this, "Không được để trống", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    db.todoDao().update(todo.copy(title = newTitle))
                    loadTodos()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDelete(todo: TodoEntity) {
        AlertDialog.Builder(this)
            .setTitle("Delete")
            .setMessage("Xóa công việc: \"${todo.title}\" ?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    db.todoDao().delete(todo)
                    loadTodos()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
