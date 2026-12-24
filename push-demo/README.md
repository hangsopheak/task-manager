# Send a push from a server

In a real app nobody types a push in the Firebase console. Something happens, and the server sends it.
Here a small Python script is the server. The app needs no new code.

```
something happens ──> your server ──> Firebase (FCM) ──> the phone
```

## Token or topic?

| | By token | By topic |
|---|---|---|
| Who gets it | one device | every device that subscribed |
| Who keeps the list | your server | Firebase |
| Delivery app | "Your food is on the way" | "Free delivery today" |
| Bank app | "You received $25 from Dara" | "The app is closed tonight for maintenance" |
| School app | "Your grade is ready" | "No class tomorrow" |

If the message is about one person, use the token. Any copy of the app can subscribe to a topic, so a topic is not private.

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

## 2. Send by token

1. Copy the token from Logcat (filter `FCM`), then swipe the app away.
2. Run `python send_push.py` and choose **1**.
3. Paste the token, then type a title and a body, like `Order update` and `Your food is on the way`.

## 3. Send by topic

1. Run `python send_push.py`, choose **2** and paste the token. The device now follows `promotions`.
2. Run it again and choose **3**. Type `Free delivery today`. This time it asks for no token.

## It does not work?

- **`Requested entity was not found` or `NotRegistered`**: the token is old. Copy it again from Logcat.
- **`SenderId mismatch`**: the key and the app belong to different Firebase projects.
- **`not a valid FCM registration token`**: part of the token is missing.
- **It says Sent, but nothing shows**: see "Nothing arrives?" in [TEST-PUSH.md](../TEST-PUSH.md).
  With the app open, the **Reminders** switch must be on.
