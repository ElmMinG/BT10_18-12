package vn.iotstar.bt10

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    lateinit var dbHelper: DatabaseHelper
    lateinit var listView: ListView
    lateinit var fab: FloatingActionButton
    var userId: Int = -1
    lateinit var taskList: ArrayList<Task>
    lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Lấy userId được truyền từ Login
        userId = intent.getIntExtra("USER_ID", -1)
        dbHelper = DatabaseHelper(this)

        listView = findViewById(R.id.listView)
        fab = findViewById(R.id.fabAdd)

        loadTasks()

        // Thêm công việc
        fab.setOnClickListener {
            showTaskDialog(null)
        }

        // Sửa/Xóa công việc khi nhấn vào item
        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedTask = taskList[position]
            showOptionsDialog(selectedTask)
        }
    }

    private fun loadTasks() {
        taskList = dbHelper.getTasks(userId)
        // Hiển thị title lên ListView
        val titles = taskList.map { it.title }
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, titles)
        listView.adapter = adapter
    }

    // Dialog để Thêm hoặc Sửa
    private fun showTaskDialog(task: Task?) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(if (task == null) "Thêm công việc" else "Sửa công việc")

        val view = LayoutInflater.from(this).inflate(R.layout.dialog_task, null)
        val edtTitle = view.findViewById<EditText>(R.id.edtTaskTitle)
        val edtDesc = view.findViewById<EditText>(R.id.edtTaskDesc)

        if (task != null) {
            edtTitle.setText(task.title)
            edtDesc.setText(task.description)
        }

        builder.setView(view)

        builder.setPositiveButton("Lưu") { _, _ ->
            val title = edtTitle.text.toString()
            val desc = edtDesc.text.toString()

            if (title.isNotEmpty()) {
                if (task == null) {
                    val newTask = Task(userId = userId, title = title, description = desc)
                    dbHelper.addTask(newTask)
                } else {
                    val updatedTask = Task(id = task.id, userId = userId, title = title, description = desc)
                    dbHelper.updateTask(updatedTask)
                }
                loadTasks()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    // Dialog chọn Sửa hoặc Xóa
    private fun showOptionsDialog(task: Task) {
        val options = arrayOf("Sửa", "Xóa")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Chọn thao tác")
        builder.setItems(options) { _, which ->
            when (which) {
                0 -> showTaskDialog(task) // Sửa
                1 -> { // Xóa
                    dbHelper.deleteTask(task.id)
                    loadTasks()
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show()
                }
            }
        }
        builder.show()
    }
}