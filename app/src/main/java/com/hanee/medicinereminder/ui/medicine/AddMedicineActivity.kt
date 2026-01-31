package com.hanee.medicinereminder.ui.medicine

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.hanee.medicinereminder.databinding.ActivityAddMedicineBinding

class AddMedicineActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddMedicineBinding

    // Receives result from MedicineDetailsActivity
    private val detailsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                // Pass result back to MainActivity
                setResult(Activity.RESULT_OK, result.data)
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddMedicineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardTablet.setOnClickListener {
            animateCard(it) { openDetails("Tablet") }
        }

        binding.cardCapsule.setOnClickListener {
            animateCard(it) { openDetails("Capsule") }
        }

        binding.cardInjection.setOnClickListener {
            animateCard(it) { openDetails("Injection") }
        }

        binding.cardOther.setOnClickListener {
            animateCard(it) { openDetails("Other") }
        }
    }

    private fun openDetails(type: String) {
        val intent = Intent(this, MedicineDetailsActivity::class.java)
        intent.putExtra("type", type)
        detailsLauncher.launch(intent)
    }

    private fun animateCard(view: View, action: () -> Unit) {
        view.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .withEndAction { action() }
                    .start()
            }.start()
    }
}
