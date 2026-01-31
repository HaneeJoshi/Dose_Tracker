package com.hanee.medicinereminder.alarm

import android.app.Activity
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import com.hanee.medicinereminder.databinding.ActivityAlarmBinding

class AlarmActivity : Activity() {

    private lateinit var binding: ActivityAlarmBinding
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var medicineId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("ALARM_TEST", "Alarm Activity Opened")

        binding = ActivityAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        medicineId = intent.getStringExtra("medicineId") ?: ""

        mediaPlayer = MediaPlayer.create(
            this,
            android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
        )
        mediaPlayer.isLooping = true
        mediaPlayer.start()

        binding.btnCancel.setOnClickListener {
            stopAlarm()
            finish()
        }

        binding.btnSnooze.setOnClickListener {
            stopAlarm()
            AlarmScheduler.snooze(this, medicineId)
            finish()
        }

        binding.btnTaken.setOnClickListener {
            stopAlarm()
            MedicineManager.markTaken(this, medicineId)
            finish()
        }
    }

    private fun stopAlarm() {
        mediaPlayer.stop()
        mediaPlayer.release()
    }
}
