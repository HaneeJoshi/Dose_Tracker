package com.hanee.medicinereminder.ui.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.hanee.medicinereminder.R
import com.hanee.medicinereminder.data.api.RetrofitInstance
import com.hanee.medicinereminder.data.model.Medicine
import com.hanee.medicinereminder.data.prefs.AuthManager
import com.hanee.medicinereminder.databinding.ActivityMainBinding
import com.hanee.medicinereminder.ui.auth.LoginActivity
import com.hanee.medicinereminder.ui.medicine.AddMedicineActivity
import kotlinx.coroutines.launch
import java.util.Calendar
import com.hanee.medicinereminder.ui.document.AddDocumentActivity
import android.widget.Button
import com.hanee.medicinereminder.ui.document.DocumentListActivity
import com.hanee.medicinereminder.alarm.AlarmScheduler
import android.os.Build
import android.app.AlarmManager
import android.provider.Settings
import com.hanee.medicinereminder.alarm.AlarmNotification



class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // ===================== QUOTES =====================
    private val healthQuotes = listOf(
        "Your health is your greatest wealth.",
        "A little progress each day adds up to big results.",
        "Take care of your body — it’s the only place you live.",
        "Small habits make a big difference.",
        "Health is not valued until sickness comes.",
        "A healthy outside starts from the inside."
    )

    private var quoteIndex = 0
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var quoteRunnable: Runnable

    // ===================== DAY SELECTION =====================
    private var selectedDayView: TextView? = null
    private var selectedDayKey: String = ""

    // ===================== DATA =====================
    private val allMedicines = mutableListOf<Medicine>()
    private val displayedMedicines = mutableListOf<Medicine>()
    private lateinit var medicineAdapter: MedicineAdapter

    // ===================== ADD MEDICINE RESULT =====================
    private val addMedicineLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val medicine =
                    result.data?.getSerializableExtra("medicine") as? Medicine

                medicine?.let {
                    allMedicines.add(it)
                    if (it.days.contains(selectedDayKey)) {
                        displayedMedicines.add(it)
                        medicineAdapter.notifyItemInserted(displayedMedicines.size - 1)
                    }
                }
            }
        }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager =
                getSystemService(android.content.Context.ALARM_SERVICE) as AlarmManager

            if (!alarmManager.canScheduleExactAlarms()) {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                )
            }
        }
    }





    // ===================== ON CREATE =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AlarmNotification.createChannel(this)

        requestExactAlarmPermission()

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupDaySelection()
        setupAddMedicine()
        startQuoteRotation()


        autoSelectToday()
        loadMedicinesFromBackend()
        val addDocumentBtn = findViewById<Button>(R.id.btnAddDocument)

        addDocumentBtn.setOnClickListener {
            val intent = Intent(this, AddDocumentActivity::class.java)
            startActivity(intent)
        }

        binding.btnViewDocuments.setOnClickListener {
            startActivity(
                Intent(this, DocumentListActivity::class.java)
            )
        }
    }



    // ===================== RECYCLER =====================
    private fun setupRecyclerView() {
        medicineAdapter = MedicineAdapter(displayedMedicines) { medicine, position ->

            val id = medicine._id
            if (id == null) {
                Toast.makeText(this, "Invalid medicine ID", Toast.LENGTH_SHORT).show()
                return@MedicineAdapter
            }

            val token = AuthManager(this).getToken() ?: return@MedicineAdapter
            val bearer = "Bearer $token"

            lifecycleScope.launch {
                try {
                    val response = RetrofitInstance.api.deleteMedicine(bearer, id)

                    if (response.isSuccessful) {
                        displayedMedicines.removeAt(position)
                        allMedicines.removeIf { it._id == id }
                        medicineAdapter.notifyItemRemoved(position)

                        Toast.makeText(
                            this@MainActivity,
                            "Medicine deleted",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Delete failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }


        binding.rvMedicines.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = medicineAdapter
        }
    }

    // ===================== ADD MEDICINE =====================
    private fun setupAddMedicine() {
        binding.btnAddMedicine.setOnClickListener {
            val intent = Intent(this, AddMedicineActivity::class.java)
            addMedicineLauncher.launch(intent)
        }
    }

    // ===================== LOAD MEDICINES =====================
    private fun loadMedicinesFromBackend() {
        val token = AuthManager(this).getToken() ?: return
        val bearer = "Bearer $token"

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMedicines(bearer)
                if (response.isSuccessful) {
                    allMedicines.clear()
                    allMedicines.addAll(response.body() ?: emptyList())

                    filterMedicinesByDay(selectedDayKey)
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Failed to load medicines", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ===================== DAY SELECTION =====================
    private fun setupDaySelection() {
        val dayMap = mapOf(
            "Mon" to binding.dayMon,
            "Tue" to binding.dayTue,
            "Wed" to binding.dayWed,
            "Thu" to binding.dayThu,
            "Fri" to binding.dayFri,
            "Sat" to binding.daySat,
            "Sun" to binding.daySun
        )

        dayMap.forEach { (dayKey, view) ->
            view.setOnClickListener {

                selectedDayView?.apply {
                    setBackgroundResource(R.drawable.day_chip_bg)
                    setTextColor(getColor(android.R.color.black))
                }

                view.setBackgroundResource(R.drawable.day_chip_selected)
                view.setTextColor(getColor(android.R.color.white))

                selectedDayView = view
                selectedDayKey = dayKey

                filterMedicinesByDay(dayKey)
            }
        }
    }

    private fun filterMedicinesByDay(day: String) {
        displayedMedicines.clear()

        displayedMedicines.addAll(
            allMedicines.filter { it.days.contains(day) }
        )

        medicineAdapter.notifyDataSetChanged()
    }

    // ===================== AUTO SELECT TODAY =====================
    private fun autoSelectToday() {
        val todayKey = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }

        selectedDayKey = todayKey

        when (todayKey) {
            "Mon" -> binding.dayMon.performClick()
            "Tue" -> binding.dayTue.performClick()
            "Wed" -> binding.dayWed.performClick()
            "Thu" -> binding.dayThu.performClick()
            "Fri" -> binding.dayFri.performClick()
            "Sat" -> binding.daySat.performClick()
            "Sun" -> binding.daySun.performClick()
        }
    }

    // ===================== QUOTES =====================
    private fun startQuoteRotation() {
        quoteRunnable = object : Runnable {
            override fun run() {
                binding.tvQuote.animate()
                    .alpha(0f)
                    .setDuration(400)
                    .withEndAction {
                        binding.tvQuote.text = healthQuotes[quoteIndex]
                        binding.tvQuote.animate().alpha(1f).duration = 400
                    }

                quoteIndex = (quoteIndex + 1) % healthQuotes.size
                handler.postDelayed(this, 3000)
            }
        }
        handler.post(quoteRunnable)
    }



    // ===================== MENU =====================
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                AuthManager(this).clearToken()
                Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(quoteRunnable)
    }
}
