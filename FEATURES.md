# Auto Messaging App - Features Summary

## ✅ All Requirements Met

### 1. Automatic Notifications Every 5 Seconds ✅
- **Implementation**: `MessagingService.kt` line 49
- Uses `Handler.postDelayed()` with 5000ms interval
- Runs continuously until service is stopped

### 2. Messaging Style Notifications ✅
- **Implementation**: `MessagingService.kt` lines 143-159
- Uses `NotificationCompat.MessagingStyle`
- Displays messages in conversation format
- Shows sender name, avatar, and message content
- Each notification shows the current message only

### 3. Dynamic Shortcuts Published ✅
- **Implementation**: `MessagingService.kt` lines 185-206
- Uses `ShortcutManagerCompat.pushDynamicShortcut()`
- Creates shortcuts with person information
- Associates shortcuts with notifications
- Enables avatar display on the left side of notifications

### 4. Per-Person Notification Grouping ✅

- **Implementation**: `MessagingService.kt` lines 141-142, 186
- Each message gets a unique notification ID (1, 2, 3, 4...)
- Messages from the same person share a group key (shortcutId)
- A group summary notification is created for each person (IDs 1000-1004)
- Multiple messages from the same person are grouped together visually
- **Example**:
    - Notification #1: Alice's message → Group: contact_0
    - Notification #2: Bob's message → Group: contact_1
    - Notification #3: Carol's message → Group: contact_2
    - Notification #6: Alice's second message → Group: contact_0 (groups with notification #1)
    - Summary Notification #1000: Shows "Alice Johnson - New messages" (when expanded shows all
      Alice's messages)

## Key Components

### MessagingService
- **Type**: Foreground Service
- **Purpose**: Generates notifications continuously
- **Channels**:
      - Service Channel (LOW importance) - for foreground notification
    - Messaging Channel (HIGH importance) - for message notifications

### MainActivity
- **Features**:
    - Permission request for POST_NOTIFICATIONS (Android 13+)
    - Start/Stop buttons
    - Status display
    - Service lifecycle management

### Data
- **5 Contacts**: Alice Johnson, Bob Smith, Carol White, David Brown, Emma Davis
- **10 Messages**: Varied conversation messages
- **Avatars**: Blue circular icon with person silhouette
- **Individual Notification IDs**: Sequential (1, 2, 3, 4, 5...)
- **Summary Notification IDs**: 1000 (Alice), 1001 (Bob), 1002 (Carol), 1003 (David), 1004 (Emma)

## Notification Features

Each notification includes:

- ✅ Unique ID per message (enables separate notifications)
- ✅ Messaging style UI
- ✅ Contact shortcut (enables avatar)
- ✅ Person object with name and icon
- ✅ Only the current message from that person
- ✅ Timestamps for each message
- ✅ Group key matching the person
- ✅ Tap to open app
- ✅ Auto-cancel on tap

## Grouping Behavior

### How It Works

1. Each message gets a unique notification ID (1, 2, 3, 4...)
2. Each message has a group key based on the sender (e.g., "contact_0" for Alice)
3. A summary notification is created/updated for each person
4. When multiple messages from the same person exist:
    - On collapsed view: Shows the summary notification ("Alice Johnson - New messages")
    - On expanded view: Shows all individual messages from that person
5. Each person's group is independent

### Example Timeline

```
5s:  Alice sends "Hey!" → Notification #1 created (Group: contact_0)
                        → Summary #1000 created for Alice
10s: Bob sends "Coffee?" → Notification #2 created (Group: contact_1)
                         → Summary #1001 created for Bob
15s: Carol sends "Game?" → Notification #3 created (Group: contact_2)
                         → Summary #1002 created for Carol
20s: Alice sends "Yes!" → Notification #6 created (Group: contact_0)
                        → Summary #1000 updated (Alice now has 2 messages grouped)
25s: Emma sends "Thanks!" → Notification #4 created (Group: contact_4)
                          → Summary #1004 created for Emma
30s: Alice sends "Great!" → Notification #11 created (Group: contact_0)
                         → Summary #1000 updated (Alice now has 3 messages grouped)
```

Result: You'll see summary notifications for each person. When expanded, all their individual
messages appear.

## Testing the App

1. **Install and Run**: Open app in Android Studio
2. **Grant Permission**: Tap START and allow notifications
3. **Observe**: New notification every 5 seconds
4. **Watch Grouping**: When a person sends multiple messages, they group under a summary
5. **Expand Groups**: Tap a summary notification to see all messages from that person
6. **Avatar Display**: Each notification shows contact avatar on left
7. **Stop**: Tap STOP to halt notification generation

## Technical Details

- **Min SDK**: 28 (Android 9.0)
- **Target SDK**: 36
- **Language**: Kotlin
- **Architecture**: Service-based with Handler for timing
- **Permissions**: POST_NOTIFICATIONS, FOREGROUND_SERVICE
- **Libraries**: AndroidX Core, AppCompat, Material Design

