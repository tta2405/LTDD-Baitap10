package vn.hcmute.baitap10

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val edtUsername = findViewById<EditText>(R.id.edtUsername)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        val db = AppDatabase.get(this)

        btnRegister.setOnClickListener {
            val username = edtUsername.text.toString().trim()
            val pass = edtPassword.text.toString()

            if (username.isBlank() || pass.isBlank()) {
                Toast.makeText(this, "Nhập đủ username/password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existed = db.userDao().findByUsername(username)
                if (existed != null) {
                    Toast.makeText(this@RegisterActivity, "Username đã tồn tại", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                db.userDao().insert(
                    UserEntity(username = username, passwordHash = PasswordUtil.sha256(pass))
                )

                Toast.makeText(this@RegisterActivity, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                finish() // quay về Login
            }
        }
    }
}
