from pathlib import Path

import firebase_admin
from firebase_admin import credentials, messaging

# the key proves to Firebase that we are the server, so it never goes in Git or in an app
KEY_FILE = Path(__file__).parent / "service-account.json"
TOPIC = "promotions"


# one device: "Your food is on the way"
def send_to_token(token, title, body):
    message = messaging.Message(
        token=token,
        notification=messaging.Notification(title=title, body=body),
    )
    print("Sent:", messaging.send(message))


# every device that subscribed: "Free delivery today"
def send_to_topic(title, body):
    message = messaging.Message(
        topic=TOPIC,
        notification=messaging.Notification(title=title, body=body),
    )
    print("Sent:", messaging.send(message))


# the server can subscribe a device, and an app can do it for itself with subscribeToTopic()
def subscribe(token):
    result = messaging.subscribe_to_topic([token], TOPIC)
    if result.success_count == 1:
        print("Subscribed to", TOPIC)
    else:
        print("Failed:", result.errors[0].reason)


def ask(question):
    return input(question + ": ").strip()


def main():
    if not KEY_FILE.exists():
        print("Missing service-account.json. See step 1 in README.md.")
        return
    firebase_admin.initialize_app(credentials.Certificate(str(KEY_FILE)))

    print("1. Send to one device (token)")
    print("2. Subscribe a device to the topic")
    print("3. Send to everyone on the topic")
    choice = ask("Choose 1, 2 or 3")

    try:
        if choice == "1":
            send_to_token(ask("Token"), ask("Title"), ask("Body"))
        elif choice == "2":
            subscribe(ask("Token"))
        elif choice == "3":
            send_to_topic(ask("Title"), ask("Body"))
        else:
            print("Choose 1, 2 or 3")
    except Exception as error:
        print("Failed:", error)


if __name__ == "__main__":
    main()
