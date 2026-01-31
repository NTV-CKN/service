package com.infix.relearnservice

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.infix.relearnservice.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var timePicker: MaterialTimePicker
    private var calendar: Calendar? = null
    private lateinit var alarmManager: AlarmManager


    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        createChannelId()
        alarmManager = this.getSystemService(ALARM_SERVICE) as AlarmManager
        timePicker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(12)
            .setMinute(0)
            .setTitleText("Pick time")
            .setInputMode(MaterialTimePicker.INPUT_MODE_CLOCK)
            .build()

        //positive action time picker
        timePicker.addOnPositiveButtonClickListener {
            calendar = Calendar.getInstance()
            calendar!!.set(Calendar.HOUR_OF_DAY, timePicker.hour)
            calendar!!.set(Calendar.MINUTE, timePicker.minute)
            calendar!!.set(Calendar.SECOND, 0)
            calendar!!.set(Calendar.MILLISECOND, 0)

            if (calendar!!.timeInMillis <= System.currentTimeMillis()) {
                calendar!!.add(Calendar.DAY_OF_MONTH, 1)
            }
            //set time show
            binding.showTimeSet.text = "${timePicker.hour}:${timePicker.minute}"
        }

        //submit time
        binding.submitTimeSet.setOnClickListener {
            if (calendar == null) {
                Toast.makeText(this, "Please pick time", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, BroadcastShotNotification::class.java)
            //ghi đè các lần lặp lịch => tự giải quyết với requestCode
            val pi = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar!!.timeInMillis, pi)
            binding.showTimeSet.text = "Your time set"
            calendar = null
            Toast.makeText(this, "Alarm set successfully!", Toast.LENGTH_SHORT).show()
        }
        //cancel time
        binding.cancelTimeSet.setOnClickListener {
            val intent = Intent(this, BroadcastShotNotification::class.java)
            val pi = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            alarmManager.cancel(pi)
            binding.showTimeSet.text = "Your time set"
            calendar = null
            Toast.makeText(this, "Alarm cancel successfully!", Toast.LENGTH_SHORT).show()
        }
        //pick time
        binding.setTimer.setOnClickListener {
            timePicker.show(supportFragmentManager, null)
        }
    }

    private fun createChannelId() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "AlarmManager", // Phải khớp với ID ở Builder
                "Báo thức hệ thống",
                NotificationManager.IMPORTANCE_HIGH
            )
            //Đảm bảo channel id có trong service
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}