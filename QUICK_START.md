# Quick Start Guide

## Run the App

### Option 1: Android Studio

1. Open the project in Android Studio
2. Connect an Android device (API 28+) or start an emulator
3. Click Run ▶️
4. The app will install and launch

### Option 2: Command Line

```bash
./gradlew installDebug
adb shell am start -n com.cesards.playground.android.notifications/.MainActivity
```

## Using the App

### First Launch

1. App opens with "Auto Messaging App" title
2. Status shows "Stopped"
3. START button is enabled
4. STOP button is disabled

### Start Notifications

1. **Tap START button**
2. On Android 13+: Permission dialog appears → Tap "Allow"
3. On Android 12 and below: No permission needed
4. Service starts immediately
5. First notification appears within 5 seconds
6. New notification every 5 seconds after that

### What You'll See

Every 5 seconds, a new notification appears with:

- 📱 Unique notification ID (1, 2, 3, 4, ...)
- 👤 Contact avatar on the left
- 💬 Sender name (Alice, Bob, Carol, David, or Emma)
- 📝 Message text (10 different messages)
- 🕐 Timestamp
- 📦 Grouped by sender (messages from same person group together)

### Grouping Behavior

When a person sends multiple messages:

- **Collapsed**: Shows a summary notification ("Alice Johnson - New messages")
- **Expanded**: Tap to see all individual messages from that person
- Each person has their own group (max 5 groups total)

### Stop Notifications

1. **Tap STOP button**
2. Service stops immediately
3. No more notifications will appear
4. Existing notifications remain in shade

## Example Notification Flow

```
5 sec  → Notification #1: Alice Johnson: "Hey! How are you doing?"
10 sec → Notification #2: Bob Smith: "Want to grab coffee later?"
15 sec → Notification #3: Carol White: "Did you see the game last night?"
20 sec → Notification #4: David Brown: "I'm running a bit late, be there in 5!"
25 sec → Notification #5: Emma Davis: "Thanks for your help!"
30 sec → Notification #6: Alice Johnson: "Looking forward to our meeting"
35 sec → Notification #7: Bob Smith: "Can you send me that file?"
... continues until stopped
```

**Key Point**: Each person has their own notification that updates with their latest message, and
messages from the same person are grouped together!

## Notification Behavior

### Multiple Notifications

- ✅ Each message has unique ID - they don't replace each other
- ✅ Can dismiss individually
- ✅ Each shows different sender/message
- ✅ All use Messaging style
- ✅ Messages from same person automatically group together

### Avatar Display

- ✅ Blue circular icon with person silhouette
- ✅ Appears on LEFT side of notification
- ✅ Enabled by publishing shortcuts
- ✅ Associated with each contact

### Grouping

- ✅ Messages from same person share a group key
- ✅ Summary notification shows "Name - New messages"
- ✅ Expand to see all individual messages
- ✅ Each person's group is independent

### Interaction

- 📱 Tap notification → Opens app
- ❌ Swipe notification → Dismisses it
- 🔄 Notifications continue while service runs

## Troubleshooting

### No notifications appearing?

1. Check notification permission (Android 13+)
2. Check notification settings for the app
3. Ensure service is running (foreground notification visible)

### Avatar not showing?

- Avatars should appear automatically
- Shortcuts are published with each notification
- Blue person icon on circular background

### App crashes?

- Ensure Android version is 9.0+ (API 28)
- Check logcat for errors
- Verify all permissions granted

## Technical Notes

- **Service Type**: Foreground service with SPECIAL_USE type
- **Timing**: Handler-based with 5000ms delay
- **Notification IDs**: Sequential counter (1, 2, 3, ...)
- **Contacts**: Cycle through 5 contacts
- **Messages**: Cycle through 10 messages
- **Shortcuts**: Dynamic shortcuts created on-demand

## Stop and Clean Up

1. Tap STOP button in app
2. Service stops and removes foreground notification
3. Message notifications remain in shade
4. Swipe to clear individual notifications
5. Or use "Clear all" in notification shade

