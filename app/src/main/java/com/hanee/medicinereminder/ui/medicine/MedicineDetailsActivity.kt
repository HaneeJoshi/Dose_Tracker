package com.hanee.medicinereminder.ui.medicine

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hanee.medicinereminder.data.model.Medicine
import com.hanee.medicinereminder.databinding.ActivityMedicineDetailsBinding
import java.util.Calendar
import androidx.lifecycle.lifecycleScope
import com.hanee.medicinereminder.data.api.RetrofitInstance
import com.hanee.medicinereminder.data.prefs.AuthManager
import kotlinx.coroutines.launch
import com.hanee.medicinereminder.alarm.AlarmScheduler

class MedicineDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicineDetailsBinding

    // ================= DATA HOLDERS =================
    private val selectedTimes = mutableListOf<String>()
    private val selectedDays = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicineDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val type = intent.getStringExtra("type") ?: "Other"

        // ================= WEEK DAY SELECTOR =================
        setupDaySelector()

        // ================= CREATE TIME FIELDS AFTER DOSE =================
        binding.etDose.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                createTimeFields()
            }
        }

        // ================= SAVE MEDICINE =================
        binding.btnSave.setOnClickListener {

            val name = binding.etName.text.toString().trim()
            val doseText = binding.etDose.text.toString().trim()
            val totalText = binding.etTotal.text.toString().trim()

            if (name.isEmpty() || doseText.isEmpty() || totalText.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dose = doseText.toIntOrNull()
            val total = totalText.toIntOrNull()

            if (dose == null || dose <= 0 || total == null || total <= 0) {
                Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedTimes.size != dose) {
                Toast.makeText(this, "Select all time slots", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedDays.isEmpty()) {
                Toast.makeText(this, "Select at least one day", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val medicine = Medicine(
                name = name,
                type = type,
                times = selectedTimes.toList(),
                dose = dose,
                total = total,
                days = selectedDays.toList()
            )

            // 🔥 GET TOKEN
            val token = AuthManager(this).getToken()
            if (token == null) {
                Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bearer = "Bearer $token"

            // 🔥 CALL BACKEND
            lifecycleScope.launch {
                try {
                    val response = RetrofitInstance.api.addMedicine(bearer, medicine)

                    if (response.isSuccessful) {

                        val savedMedicine = response.body()
                        if (savedMedicine == null) return@launch

                        val medicineId = savedMedicine._id
                        if (medicineId.isNullOrEmpty()) return@launch

                        // 🔔 EXTRACT TIME (HH:mm)
                        val timeParts = savedMedicine.times[0].split(":")
                        val hour = timeParts[0].toInt()
                        val minute = timeParts[1].toInt()

                        // ⏰ SCHEDULE ALARM (THIS WAS MISSING)
                        try {
                            AlarmScheduler.schedule(
                                context = this@MedicineDetailsActivity,
                                medicineId = medicineId,
                                hour = hour,
                                minute = minute
                            )
                        } catch (e: SecurityException) {
                            // Alarm permission not granted — ignore
                        } catch (e: Exception) {
                            // Any other alarm error — ignore
                        }


                        // 🔁 RETURN RESULT TO AddMedicineActivity → MainActivity
                        val resultIntent = Intent().apply {
                            putExtra("medicine", savedMedicine)
                        }
                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    }



                    else {
                        Toast.makeText(
                            this@MedicineDetailsActivity,
                            "Failed to add medicine",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MedicineDetailsActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    }

    // =================================================
    // ⏰ CREATE TIME PICKERS BASED ON DOSE
    // =================================================
    private fun createTimeFields() {
        binding.timeContainer.removeAllViews()
        selectedTimes.clear()

        val dose = binding.etDose.text.toString().toIntOrNull() ?: return

        repeat(dose) { index ->
            val btn = Button(this).apply {
                text = "Select time ${index + 1}"
                setOnClickListener {
                    openTimePicker { time ->
                        text = time
                        if (selectedTimes.size > index) {
                            selectedTimes[index] = time
                        } else {
                            selectedTimes.add(time)
                        }
                    }
                }
            }
            binding.timeContainer.addView(btn)
        }
    }

    // =================================================
    // 🕒 TIME PICKER DIALOG
    // =================================================
    private fun openTimePicker(onTimeSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()

        TimePickerDialog(
            this,
            { _, hour, minute ->
                val time = String.format("%02d:%02d", hour, minute)
                onTimeSelected(time)
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            false
        ).show()
    }

    // =================================================
    // 📅 WEEK DAY SELECTOR
    // =================================================
    private fun setupDaySelector() {
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        binding.dayContainer.removeAllViews()

        days.forEach { day ->
            val btn = Button(this).apply {
                text = day
                setBackgroundResource(android.R.color.darker_gray)

                setOnClickListener {
                    if (selectedDays.contains(day)) {
                        selectedDays.remove(day)
                        setBackgroundResource(android.R.color.darker_gray)
                    } else {
                        selectedDays.add(day)
                        setBackgroundResource(android.R.color.holo_blue_light)
                    }
                }
            }
            binding.dayContainer.addView(btn)
        }
    }
}
