# Test a push notification

You send a message from the Firebase console, and it appears on your phone or emulator.
Use the `main` or `s11/final` branch. No server code is needed.

## Before you start

- Use an emulator with **Google Play** or **Google APIs**, or a real phone. It needs internet.
- Sign in to the app, open a task and tap **Remind me**. Choose **Allow** if Android asks.
- In the app's **Settings**, check that **Reminders** is on.

**Practising at home?** You cannot open the course Firebase project, so use your own:

1. Create a project at [console.firebase.google.com](https://console.firebase.google.com).
2. Add an Android app with the package name `kh.edu.rupp.taskmanagement`.
3. Download `google-services.json` and replace the one in the `app/` folder.
   To find it later: gear icon, **Project settings**, **General** tab, **Your apps**, then your Android app.
4. In **Authentication**, turn on **Email/Password**, or you cannot sign in.
5. Run the app again and tap **Create demo account**.

## 1. Copy the installation ID

The Firebase installation ID is the address of the app on this one device.
Older tutorials use a **registration token** for this. Firebase is replacing it with the installation ID.

1. Run the app from Android Studio.
2. Open **Logcat** and type `FCM` in the filter.
3. Copy the last ID after `FCM`, not the line `joined promotions`. Copy all of it, with no spaces.

## 2. Write the message

1. In the Firebase console, open **Messaging**.
2. First time: **Create your first campaign**, then **Firebase Notification messages**.
   After that: **New campaign**, then **Notifications**.
3. Type a title and a text.
4. Click **Send test message**.
5. Paste the installation ID, add it to the list and check that it is selected.

Do not click **Test** yet. The console can change, so a button may have a slightly different name.

## 3. Send it three times

| Test | Do this, then click **Test** | You should see |
|---|---|---|
| A | Swipe the app away in Recents | The notification arrives. Android shows it, and `onMessageReceived` does not run |
| B | Open the app and keep it on screen | The notification arrives. This time `onMessageReceived` runs and our code shows it |
| C | Turn **Reminders** off in Settings and keep the app open | Nothing. Our code reads the switch and stops |

Now swipe the app away with **Reminders** still off, and send again. It arrives. Can you say why?

<details>
<summary>Answer</summary>

The app is closed, so Android shows the message itself. Our code does not run, so nothing reads the switch.

</details>

## Nothing arrives?

- **Notifications are blocked.** Check the app's notification settings on the device.
- **You used Force stop or the Stop button in Android Studio.** A stopped app gets no push. Open the app again, then swipe it away.
- **The installation ID is old.** It changes when you reinstall the app or clear its data. Copy the last one in Logcat.
- **There is no installation ID in Logcat.** Check the internet and the emulator type, then run the app again.
- **The project is wrong.** The console project and `google-services.json` must be the same project.
- **It is only slow.** Wait a minute, then send again.
