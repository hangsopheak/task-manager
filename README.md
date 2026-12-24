# Task Manager

The MAD I demo app. Every session is a branch, and every commit is one teaching
step, so the git history is the material: read it top down in class.

```
git log --oneline s03/prep..s03/final   # any session, same shape
```

## Branch index

| Branch | Session | What it teaches |
|---|---|---|
| `s03/prep` | 3 | an untouched Empty Activity project, an exception to the prep rule of thumb |
| `s03/final` | 3 | first Compose UI: text, layout, the task list screen |
| `s04/final` | 4 | theming and resources: the rebrand, colors and text from resources |
| `s05/final` | 5 | state and recomposition: remember, state hoisting, event lambdas |
| `s06/final` | 6 | navigation between screens, motion, and tabs in a bar or a rail |
| `s07/final` | 7 | forms and user input: validation, dialog, the login screen |
| `s09/prep` | 9 | `s07/final` plus one commit with the networking dependencies, the other exception |
| `s09/final` | 9 | networking and sign in: Retrofit, a ViewModel with a sealed UI state, Firebase Auth |
| `s10/final` | 10 | local storage: tasks in Room, settings in DataStore, export to a file |
| `s11/final` | 11 | permissions, notifications and intents: reminders, share, a push from Firebase |
| `main` | the latest session | the newest final branch, plus this README |

Each `sNN/prep` is the previous session's final branch, so a session starts where the last one ended.

Session 8 added no app code: it runs the course API and drives it in Postman.
See the `task_management_db` repository.

To practise the Session 11 push, follow [TEST-PUSH.md](TEST-PUSH.md).
To send a push from a server, by token or by topic, follow [push-demo](push-demo/README.md).

The plan behind every branch, and the lectures that walk it, live in
Coursesmith: `courses/mad-1/demo/`.
