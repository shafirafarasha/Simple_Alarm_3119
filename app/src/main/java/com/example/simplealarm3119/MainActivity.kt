package com.example.simplealarm3119

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ============================
        // PERMISSION NOTIFIKASI (Android 13+)
        // ============================
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

        timePicker = findViewById(R.id.timePicker)
        tvStatus = findViewById(R.id.tv_Status)

        val etPesan = findViewById<EditText>(R.id.etPesan)
        val btnSetAlarm = findViewById<Button>(R.id.btn_set_alarm)
        val btnCancelAlarm = findViewById<Button>(R.id.btn_cancel_alarm)

        // ============================
        // SET ALARM
        // ============================
        btnSetAlarm.setOnClickListener {

            val pesan = etPesan.text.toString().trim()

            if (pesan.isEmpty()) {
                Toast.makeText(this, "Pesan tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
            calendar.set(Calendar.MINUTE, timePicker.minute)
            calendar.set(Calendar.SECOND, 0)

            // Jika waktu sudah lewat → alarm besok
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }

            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(this, AlarmReceiver::class.java)
            intent.putExtra("PESAN", pesan)

            val pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }

            tvStatus.text =
                "Alarm diatur: ${timePicker.hour}:${String.format("%02d", timePicker.minute)}"
            Toast.makeText(this, "Alarm diatur dengan pesan: $pesan", Toast.LENGTH_SHORT).show()
        }

        // ============================
        // CANCEL ALARM
        // ============================
        btnCancelAlarm.setOnClickListener {

            val intent = Intent(this, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)

            tvStatus.text = "Alarm dibatalkan"
            Toast.makeText(this, "Alarm berhasil dibatalkan", Toast.LENGTH_SHORT).show()
        }
    }
}
