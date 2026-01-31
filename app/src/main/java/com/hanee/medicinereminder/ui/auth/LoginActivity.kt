package com.hanee.medicinereminder.ui.auth

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.hanee.medicinereminder.databinding.ActivityLoginBinding
import com.hanee.medicinereminder.ui.main.MainActivity
import com.hanee.medicinereminder.utils.ValidationUtils
import com.hanee.medicinereminder.data.api.RetrofitInstance
import com.hanee.medicinereminder.data.model.LoginRequest
import com.hanee.medicinereminder.data.prefs.AuthManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ AUTO LOGIN (this MUST be inside onCreate)
        val token = AuthManager(this).getToken()
        if (token != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // ============================
        // LOGIN BUTTON ACTION
        // ============================
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            when {
                email.isEmpty() -> binding.etEmail.error = "Email required"
                !ValidationUtils.isValidEmail(email) -> binding.etEmail.error = "Enter a valid email"
                pass.isEmpty() -> binding.etPassword.error = "Password required"
                !ValidationUtils.isValidPassword(pass) -> binding.etPassword.error = "Password must be at least 6 characters"

                else -> {
                    // Call backend login
                    loginUser(email, pass)
                }
            }
        }

        // OPEN SIGNUP PAGE
        binding.tvSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        // OPEN FORGOT PASSWORD PAGE
        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    // ===========================================
    // 🔥 BACKEND LOGIN FUNCTION (Outside onCreate)
    // ===========================================
    private fun loginUser(email: String, password: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.login(LoginRequest(email, password))

                if (response.isSuccessful) {
                    val token = response.body()?.token ?: ""
                    AuthManager(this@LoginActivity).saveToken(token)

                    Toast.makeText(this@LoginActivity, "Login Successful", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
