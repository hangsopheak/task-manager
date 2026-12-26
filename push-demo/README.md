# Send a push from a server

In a real app nobody types a push in the Firebase console. Something happens, and the server sends it.
Here a small Python script is the server.

```
something happens ──> your server ──> Firebase (FCM) ──> the phone
```

## Installation ID or topic?

| | By installation ID | By topic |
|---|---|---|
| Who gets it | one device | every device whose app joined |
| Who keeps the list | your server | Firebase |
| Delivery app | "Your food is on the way" | "Free delivery today" |
| Bank app | "You received $25 from Dara" | "The app is closed tonight for maintenance" |
| School app | "Your grade is ready" | "No class tomorrow" |

If the message is about one person, use the installation ID. Any copy of the app can join a topic, so a topic is not private.

## 1. Set up once

You need Python 3.9 or newer, and a push from the console must already work. See [TEST-PUSH.md](../TEST-PUSH.md).

1. In the Firebase console, open the gear icon, **Project settings**, **Service accounts**.
2. Click **Generate new private key** and save the file in this folder as `service-account.json`.
   It must come from the same project as `app/google-services.json`.
3. In a terminal:

```
cd push-demo
python3 -m venv .venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate
pip install -r requirements.txt
```

**The key is a password.** Never commit it, share it or put it inside an app. Git ignores it here.

## 2. Send by installation ID

1. Copy the last installation ID from Logcat (filter `FCM`), then swipe the app away.
2. Run `python send_push.py` and choose **1**.
3. Paste the installation ID, then type a title and a body, like `Order update` and `Your food is on the way`.

## 3. Send by topic

The app joins the topic `promotions` by itself each time it starts, in `TaskManagementApplication.kt`:

```kotlin
FirebaseMessaging.getInstance().subscribeToTopic("promotions")
```

1. Open the app once. Logcat (filter `FCM`) shows `joined promotions`. Then swipe the app away.
2. Run `python send_push.py` and choose **2**. Type a title and `Free delivery today`. It asks for no installation ID.

## It does not work?

- **`NotRegistered`**: the installation ID is old, or part of it is missing. Copy the last one in Logcat.
- **`SenderId mismatch`**: the key and the app belong to different Firebase projects.
- **It says Sent, but nothing shows**: see "Nothing arrives?" in [TEST-PUSH.md](../TEST-PUSH.md).
  With the app open, the **Reminders** switch must be on.
