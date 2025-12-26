package vn.hcmute.baitap10

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Nếu đã login thì đi thẳng vào Todo
        if (Session.getUserId(this) != -1L) {
            startActivity(Intent(this, TodoListActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val edtUsername = findViewById<EditText>(R.id.edtUsername)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoRegister = findViewById<Button>(R.id.btnGoRegister)

        val db = AppDatabase.get(this)

        btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLogin.setOnClickListener {
            val username = edtUsername.text.toString().trim()
            val pass = edtPassword.text.toString()

            if (username.isBlank() || pass.isBlank()) {
                Toast.makeText(this, "Nhập đủ username/password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = db.userDao().findByUsername(username)
                if (user == null) {
                    Toast.makeText(this@LoginActivity, "Tài khoản không tồn tại", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                if (user.passwordHash != PasswordUtil.sha256(pass)) {
                    Toast.makeText(this@LoginActivity, "Sai mật khẩu", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                Session.setUserId(this@LoginActivity, user.id)
                startActivity(Intent(this@LoginActivity, TodoListActivity::class.java))
                finish()
            }
        }
    }
}
