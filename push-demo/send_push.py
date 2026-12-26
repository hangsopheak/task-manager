from pathlib import Path

import firebase_admin
from firebase_admin import credentials, messaging

# the key proves to Firebase that we are the server, so it never goes in Git or in an app
KEY_FILE = Path(__file__).parent / "service-account.json"


# one device: "Your food is on the way"
def send_to_device(installation_id, title, body):
    message = messaging.Message(
        fid=installation_id,
        notification=messaging.Notification(title=title, body=body),
    )
    print("Sent:", messaging.send(message))


def ask(question):
    return input(question + ": ").strip()


def main():
    if not KEY_FILE.exists():
        print("Missing service-account.json. See step 1 in README.md.")
        return
    firebase_admin.initialize_app(credentials.Certificate(str(KEY_FILE)))

    try:
        send_to_device(ask("Installation ID"), ask("Title"), ask("Body"))
    except Exception as error:
        print("Failed:", error)


if __name__ == "__main__":
    main()
