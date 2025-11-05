package com.cesards.playground.android.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

class MessagingService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var notificationCounter = 0
    private lateinit var notificationManager: NotificationManager

    private val messages = listOf(
        "Hey! How are you doing?",
        "Want to grab coffee later?",
        "Did you see the game last night?",
        "I'm running a bit late, be there in 5!",
        "Thanks for your help!",
        "Looking forward to our meeting",
        "Can you send me that file?",
        "Great work on the presentation!",
        "Let's catch up soon",
        "Hope you're having a great day!"
    )

    private val senderNames = listOf(
        "Alice Johnson",
        "Bob Smith",
        "Carol White",
        "David Brown",
        "Emma Davis"
    )

    private val notificationRunnable = object : Runnable {
        override fun run() {
            createMessagingNotification()
            handler.postDelayed(this, 5000) // 5 seconds
        }
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Start as foreground service
        val foregroundNotification = createForegroundNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                FOREGROUND_SERVICE_ID,
                foregroundNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(FOREGROUND_SERVICE_ID, foregroundNotification)
        }

        // Start sending notifications
        handler.post(notificationRunnable)

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(notificationRunnable)
    }

    private fun createNotificationChannels() {
        val serviceChannel = NotificationChannel(
            SERVICE_CHANNEL_ID,
            "Messaging Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps the messaging service running"
        }

        val messagingChannel = NotificationChannel(
            MESSAGING_CHANNEL_ID,
            "Messages",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Incoming message notifications"
        }

        notificationManager.createNotificationChannel(serviceChannel)
        notificationManager.createNotificationChannel(messagingChannel)
    }

    private fun createForegroundNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)
            .setContentTitle("Auto Messaging Active")
            .setContentText("Generating message notifications...")
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createMessagingNotification() {
        notificationCounter++

        // Select sender and message
        val senderName = senderNames[notificationCounter % senderNames.size]
        val messageText = messages[notificationCounter % messages.size]
        val shortcutId = "contact_${notificationCounter % senderNames.size}"
        val personIndex = notificationCounter % senderNames.size

        // Each message gets a unique notification ID
        val notificationId = notificationCounter

        // Create and push shortcut
        createShortcut(shortcutId, senderName)

        // Create Person (using androidx.core.app.Person)
        val sender = androidx.core.app.Person.Builder()
            .setName(senderName)
            .setIcon(IconCompat.createWithResource(this, R.drawable.avatar_person))
            .setKey(shortcutId)
            .setImportant(true)
            .build()

        // Create messaging style
        val messagingStyle = NotificationCompat.MessagingStyle(
            androidx.core.app.Person.Builder()
                .setName("Me")
                .build()
        )
            .setConversationTitle(senderName)

        // Add message to messaging style
        messagingStyle.addMessage(messageText, System.currentTimeMillis(), sender)

        // Create intent to open the app
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Build notification
        val notification = NotificationCompat.Builder(this, MESSAGING_CHANNEL_ID)
            .setStyle(messagingStyle)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setShortcutId(shortcutId)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setGroup(shortcutId) // Group notifications by person
            .build()

        // Post the individual notification
        notificationManager.notify(notificationId, notification)

        // Create and post group summary notification for this person
        createGroupSummaryNotification(shortcutId, senderName, personIndex)
    }

    private fun createGroupSummaryNotification(
        shortcutId: String,
        personName: String,
        personIndex: Int
    ) {
        val summaryId = 1000 + personIndex

        val summaryIntent = Intent(this, MainActivity::class.java)
        val summaryPendingIntent = PendingIntent.getActivity(
            this,
            summaryId,
            summaryIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val summaryNotification = NotificationCompat.Builder(this, MESSAGING_CHANNEL_ID)
            .setContentTitle(personName)
            .setContentText("New messages")
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setGroup(shortcutId)
            .setGroupSummary(true) // This makes it a summary notification
            .setAutoCancel(true)
            .setContentIntent(summaryPendingIntent)
            .build()

        notificationManager.notify(summaryId, summaryNotification)
    }

    private fun createShortcut(shortcutId: String, personName: String) {
        val shortcut = ShortcutInfoCompat.Builder(this, shortcutId)
            .setShortLabel(personName)
            .setLongLabel(personName)
            .setIcon(IconCompat.createWithResource(this, R.drawable.avatar_person))
            .setIntent(
                Intent(this, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                }
            )
            .setLongLived(true)
            .setPerson(
                androidx.core.app.Person.Builder()
                    .setName(personName)
                    .setIcon(IconCompat.createWithResource(this, R.drawable.avatar_person))
                    .setKey(shortcutId)
                    .setImportant(true)
                    .build()
            )
            .build()

        ShortcutManagerCompat.pushDynamicShortcut(this, shortcut)
    }

    companion object {
        private const val SERVICE_CHANNEL_ID = "messaging_service_channel"
        private const val MESSAGING_CHANNEL_ID = "messaging_channel"
        private const val FOREGROUND_SERVICE_ID = 1
        private const val NOTIFICATION_GROUP_KEY =
            "com.cesards.playground.android.notifications.MESSAGES"
    }
}
