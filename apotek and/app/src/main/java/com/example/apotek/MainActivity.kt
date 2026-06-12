package com.example.apotek

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var rememberCheckBox: CheckBox
    private lateinit var loginButton: Button

    private val client = OkHttpClient()
    private lateinit var sessionManager: SessionManager

    private val loginUrl = "http://10.0.2.2/api/login.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            openAdminDashboard()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        usernameEditText = findViewById(R.id.usernameEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        rememberCheckBox = findViewById(R.id.rememberCheckBox)
        loginButton = findViewById(R.id.loginButton)

        loginButton.setOnClickListener { submitLogin() }
    }

    private fun submitLogin() {
        val username = usernameEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (username.isEmpty()) {
            usernameEditText.error = "Username wajib diisi"
            usernameEditText.requestFocus()
            return
        }

        if (password.isEmpty()) {
            passwordEditText.error = "Password wajib diisi"
            passwordEditText.requestFocus()
            return
        }

        // Mode demo: login admin dan petugas
        if (username == "admin" && password == "admin123") {
            sessionManager.saveLogin(
                username = username,
                adminName = "Pak Budi", // Ganti sesuai nama admin yang kamu inginkan
                role = SessionManager.ROLE_ADMIN,
                keepLoggedIn = rememberCheckBox.isChecked
            )
            Toast.makeText(this@MainActivity, "Login berhasil sebagai Admin!", Toast.LENGTH_LONG).show()
            openAdminDashboard()
            return
        }

        if (username == "petugas" && password == "petugas123") {
            sessionManager.saveLogin(
                username = username,
                adminName = "Bu Siti", // Ganti sesuai nama petugas yang kamu inginkan
                role = SessionManager.ROLE_PETUGAS,
                keepLoggedIn = rememberCheckBox.isChecked
            )
            Toast.makeText(this@MainActivity, "Login berhasil sebagai Petugas!", Toast.LENGTH_LONG).show()
            openAdminDashboard()
            return
        }

        if (username == "pelanggan" && password == "pelanggan123") {
            sessionManager.saveLogin(
                username = username,
                adminName = "Andi", // Ganti sesuai nama pelanggan yang kamu inginkan
                role = SessionManager.ROLE_PELANGGAN,
                keepLoggedIn = rememberCheckBox.isChecked
            )
            Toast.makeText(this@MainActivity, "Login berhasil sebagai Pelanggan!", Toast.LENGTH_LONG).show()
            openAdminDashboard()
            return
        }

        loginButton.isEnabled = false
        loginButton.text = "Memproses..."

        val requestBody = FormBody.Builder()
            .add("username", username)
            .add("password", password)
            .add("remember_me", rememberCheckBox.isChecked.toString())
            .build()

        val request = Request.Builder()
            .url(loginUrl)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                runOnUiThread {
                    resetLoginButton()
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal terhubung ke server: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                val responseBody = response.body?.string().orEmpty()

                runOnUiThread {
                    resetLoginButton()

                    try {
                        val json = JSONObject(responseBody)
                        val success = json.optBoolean("success", false)
                        val message = json.optString("message", "Respon server tidak valid")

                        if (success) {
                            val data = json.optJSONObject("data")
                            val adminName = data?.optString("nama").orEmpty().ifBlank { username }

                            sessionManager.saveLogin(
                                username = username,
                                adminName = adminName,
                                role = SessionManager.ROLE_ADMIN,
                                keepLoggedIn = rememberCheckBox.isChecked
                            )

                            Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                            openAdminDashboard()
                        } else {
                            Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "Respon server tidak bisa dibaca: $responseBody",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        })
    }

    private fun openAdminDashboard() {
        startActivity(Intent(this, AdminDashboardActivity::class.java))
        finish()
    }

    private fun resetLoginButton() {
        loginButton.isEnabled = true
        loginButton.text = getString(R.string.login_button)
    }
}
