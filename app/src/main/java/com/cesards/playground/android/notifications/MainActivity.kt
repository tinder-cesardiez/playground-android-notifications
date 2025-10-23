package com.cesards.playground.android.notifications

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private var isServiceRunning = false
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var statusText: TextView

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startMessagingService()
        } else {
            Toast.makeText(
                this,
                "Notification permission is required to show messages",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)
        statusText = findViewById(R.id.statusText)

        startButton.setOnClickListener {
            checkPermissionAndStart()
        }

        stopButton.setOnClickListener {
            stopMessagingService()
        }

        updateUI()
    }

    private fun checkPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    startMessagingService()
                }

                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            startMessagingService()
        }
    }

    private fun startMessagingService() {
        val intent = Intent(this, MessagingService::class.java)
        ContextCompat.startForegroundService(this, intent)
        isServiceRunning = true
        updateUI()
        Toast.makeText(this, "Messaging service started", Toast.LENGTH_SHORT).show()
    }

    private fun stopMessagingService() {
        val intent = Intent(this, MessagingService::class.java)
        stopService(intent)
        isServiceRunning = false
        updateUI()
        Toast.makeText(this, "Messaging service stopped", Toast.LENGTH_SHORT).show()
    }

    private fun updateUI() {
        if (isServiceRunning) {
            startButton.isEnabled = false
            stopButton.isEnabled = true
            statusText.text =
                "Status: Running\n\nNew message notifications will appear every 5 seconds"
        } else {
            startButton.isEnabled = true
            stopButton.isEnabled = false
            statusText.text =
                "Status: Stopped\n\nClick START to begin receiving message notifications"
        }
    }
}