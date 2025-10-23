# Auto Messaging App

An Android application that automatically generates system notifications with Messaging style every
5 seconds.

## Features

- ✅ **Automatic Message Notifications**: Generates a new notification every 5 seconds
- ✅ **Messaging Style**: Uses Android's MessagingStyle for proper message UI
- ✅ **Dynamic Shortcuts**: Creates and publishes shortcuts for each contact to enable avatar display
- ✅ **Unique Notification IDs**: Each notification has a different ID for testing purposes
- ✅ **Multiple Contacts**: Rotates through 5 different simulated contacts
- ✅ **Varied Messages**: Uses 10 different message templates
- ✅ **Contact Avatars**: Each contact has an avatar icon displayed in the notification
- ✅ **Foreground Service**: Runs as a foreground service for reliability

## How It Works

1. **Start the Service**: Tap the "START" button to begin generating notifications
2. **Permission Request**: On Android 13+, the app will request notification permission
3. **Automatic Notifications**: Every 5 seconds, a new message notification appears with:
    - A unique notification ID
    - Messaging style UI
    - Contact shortcut with avatar
    - Random sender from the contact list
    - Random message text
    - Conversation history (shows previous message)

4. **Stop the Service**: Tap the "STOP" button to stop generating notifications

## Technical Implementation

### Key Components

- **MessagingService**: Foreground service that generates notifications using a Handler with
  5-second intervals
- **Messaging Style**: Uses `NotificationCompat.MessagingStyle` for proper message display
- **Shortcuts**: Creates dynamic shortcuts using `ShortcutManagerCompat.pushDynamicShortcut()`
- **Person API**: Uses both Android's `Person` and AndroidX's `Person` for compatibility
- **Notification Channels**: Two channels - one for service, one for messages

### Contacts

The app cycles through these 5 contacts:

1. Alice Johnson
2. Bob Smith
3. Carol White
4. David Brown
5. Emma Davis

### Message Templates

10 different message templates including:

- "Hey! How are you doing?"
- "Want to grab coffee later?"
- "Did you see the game last night?"
- And more...

## Requirements

- **Min SDK**: 28 (Android 9.0)
- **Target SDK**: 36
- **Permissions**:
    - `POST_NOTIFICATIONS` (Android 13+)
    - `FOREGROUND_SERVICE`
    - `FOREGROUND_SERVICE_SPECIAL_USE`

## Build and Run

```bash
./gradlew assembleDebug
./gradlew installDebug
```

Or open in Android Studio and run the app.

## Notification Features

Each notification includes:

- Small icon (email icon)
- Sender's name and avatar
- Message text
- Timestamp
- Previous message for context
- Tap to open the app
- Auto-cancel when tapped

## Testing

The unique notification ID for each notification allows you to test:

- Multiple notifications in the notification shade
- Notification grouping behavior
- Individual notification dismissal
- Notification history

## Notes

- The service runs in the foreground to ensure reliable notification delivery
- A persistent notification shows "Auto Messaging Active" while the service is running
- Each notification is independent and can be dismissed individually
- Shortcuts are dynamically created and associated with notifications for proper avatar display
