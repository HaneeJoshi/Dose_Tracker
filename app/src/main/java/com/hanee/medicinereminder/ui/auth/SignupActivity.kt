package com.hanee.medicinereminder.ui.auth

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.hanee.medicinereminder.databinding.ActivitySignupBinding
import com.hanee.medicinereminder.utils.ValidationUtils
import com.hanee.medicinereminder.data.api.RetrofitInstance
import com.hanee.medicinereminder.data.model.SignupRequest
import com.hanee.medicinereminder.data.prefs.AuthManager
import com.hanee.medicinereminder.ui.main.MainActivity
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignup.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            // ------------------------------
            // VALIDATION
            // ------------------------------
            when {
                name.isEmpty() -> {
                    binding.etName.error = "Name required"
                    return@setOnClickListener
                }
                !ValidationUtils.isValidName(name) -> {
                    binding.etName.error = "Name must be at least 3 letters"
                    return@setOnClickListener
                }
                email.isEmpty() -> {
                    binding.etEmail.error = "Email required"
                    return@setOnClickListener
                }
                !ValidationUtils.isValidEmail(email) -> {
                    binding.etEmail.error = "Enter a valid email"
                    return@setOnClickListener
                }
                password.isEmpty() -> {
                    binding.etPassword.error = "Password required"
                    return@setOnClickListener
                }
                !ValidationUtils.isValidPassword(password) -> {
                    binding.etPassword.error = "Password must be at least 6 characters"
                    return@setOnClickListener
                }
            }

            // ------------------------------
            // CALL BACKEND SIGNUP
            // ------------------------------
            signupUser(name, email, password)
        }
    }

    // =====================================================================
    // 🔥 REAL WORK — SEND SIGNUP REQUEST TO BACKEND
    // =====================================================================
    private fun signupUser(name: String, email: String, password: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.signup(
                    SignupRequest(name, email, password)
                )

                if (response.isSuccessful) {

                    val token = response.body()?.token ?: ""
                    AuthManager(this@SignupActivity).saveToken(token)

                    Toast.makeText(
                        this@SignupActivity,
                        "Account Created Successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(Intent(this@SignupActivity, MainActivity::class.java))
                    finish()

                } else {
                    // SHOW FULL BACKEND ERROR


                    val errorText = response.errorBody()?.string() ?: "Unknown error"
                    println("🔥 SIGNUP ERROR: $errorText")

                    Toast.makeText(
                        this@SignupActivity,
                        "Signup failed: $errorText",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@SignupActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}