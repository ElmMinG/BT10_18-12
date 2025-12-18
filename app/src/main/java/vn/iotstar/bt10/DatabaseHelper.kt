package vn.iotstar.bt10

// DatabaseHelper.kt
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ToDoListApp.db"
        private const val DATABASE_VERSION = 1

        // Bảng User
        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password"

        // Bảng Task
        const val TABLE_TASKS = "tasks"
        const val COL_TASK_ID = "id"
        const val COL_TASK_USER_ID = "user_id"
        const val COL_TITLE = "title"
        const val COL_DESC = "description"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Tạo bảng Users
        val createUsersTable = ("CREATE TABLE $TABLE_USERS (" +
                "$COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_USERNAME TEXT, " +
                "$COL_PASSWORD TEXT)")
        db?.execSQL(createUsersTable)

        // Tạo bảng Tasks
        val createTasksTable = ("CREATE TABLE $TABLE_TASKS (" +
                "$COL_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TASK_USER_ID INTEGER, " +
                "$COL_TITLE TEXT, " +
                "$COL_DESC TEXT)")
        db?.execSQL(createTasksTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    // --- CHỨC NĂNG USER ---
    fun addUser(user: String, pass: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_USERNAME, user)
        values.put(COL_PASSWORD, pass)
        val success = db.insert(TABLE_USERS, null, values)
        db.close()
        return success
    }

    fun checkUser(user: String, pass: String): Int {
        val db = this.readableDatabase
        val columns = arrayOf(COL_USER_ID)
        val selection = "$COL_USERNAME = ? AND $COL_PASSWORD = ?"
        val selectionArgs = arrayOf(user, pass)
        val cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null)

        var userId = -1
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))
        }
        cursor.close()
        db.close()
        return userId // Trả về -1 nếu sai, trả về ID nếu đúng
    }

    // --- CHỨC NĂNG TASK ---
    fun addTask(task: Task): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TASK_USER_ID, task.userId)
        values.put(COL_TITLE, task.title)
        values.put(COL_DESC, task.description)
        val success = db.insert(TABLE_TASKS, null, values)
        db.close()
        return success
    }

    fun getTasks(userId: Int): ArrayList<Task> {
        val taskList = ArrayList<Task>()
        val db = this.readableDatabase
        val selectQuery = "SELECT * FROM $TABLE_TASKS WHERE $COL_TASK_USER_ID = ?"
        val cursor = db.rawQuery(selectQuery, arrayOf(userId.toString()))

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC))
                taskList.add(Task(id, userId, title, desc))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return taskList
    }

    fun updateTask(task: Task): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TITLE, task.title)
        values.put(COL_DESC, task.description)
        val success = db.update(TABLE_TASKS, values, "$COL_TASK_ID=?", arrayOf(task.id.toString()))
        db.close()
        return success
    }

    fun deleteTask(taskId: Int): Int {
        val db = this.writableDatabase
        val success = db.delete(TABLE_TASKS, "$COL_TASK_ID=?", arrayOf(taskId.toString()))
        db.close()
        return success
    }
}