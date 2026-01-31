package com.hanee.medicinereminder.ui.auth

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hanee.medicinereminder.databinding.ActivityForgotPasswordBinding
import com.hanee.medicinereminder.utils.ValidationUtils
class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSendReset.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()

            when {
                email.isEmpty() -> {
                    binding.etEmail.error = "Email required"
                }
                !ValidationUtils.isValidEmail(email) -> {
                    binding.etEmail.error = "Enter a valid email"
                }
                else -> {
                    Toast.makeText(this, "Reset link sent!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

    }
}
