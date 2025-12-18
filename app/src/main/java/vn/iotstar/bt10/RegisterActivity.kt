package vn.iotstar.bt10

// RegisterActivity.kt
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = DatabaseHelper(this)
        val edtUser = findViewById<EditText>(R.id.edtRegUser)
        val edtPass = findViewById<EditText>(R.id.edtRegPass)
        val btnReg = findViewById<Button>(R.id.btnRegSubmit)

        btnReg.setOnClickListener {
            val user = edtUser.text.toString()
            val pass = edtPass.text.toString()

            if (user.isNotEmpty() && pass.isNotEmpty()) {
                val status = dbHelper.addUser(user, pass)
                if (status > -1) {
                    Toast.makeText(this, "Đăng ký thành công", Toast.LENGTH_SHORT).show()
                    finish() // Quay lại màn hình đăng nhập
                } else {
                    Toast.makeText(this, "Đăng ký thất bại", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Vui lòng nhập đầy đủ", Toast.LENGTH_SHORT).show()
            }
        }
    }
}