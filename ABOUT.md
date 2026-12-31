# About VisionBoard+

VisionBoard+ is an Android app for keeping your goals in front of you. It holds a picture board of what you are working towards, your upcoming events with reminders, and your notes, with a daily motivation message and Bible verse on the home screen.

It works without an account. Signing in adds a cloud copy of your visions, events and notes.

## What is in the app

### Home
- A greeting that uses your name and the time of day.
- The day's motivation message from [ZenQuotes.io](https://zenquotes.io). The last one fetched is kept for when you are offline.
- A daily Bible verse from a small list shipped with the app (five verses at present).
- Cards that open the Vision Board, Events, Notes and Updates.
- **Build your vision** opens Canva, or Canva's website if the app is not installed.

### Vision Board
- Add a vision with a title, description and photo, shown as a collage.
- Change the board background to a colour, a gradient or your own photo.
- Share a picture to VisionBoard+ from Canva or any other app, give it a title and it joins the board. One picture at a time; videos and PDFs are not accepted.
- Added photos are turned upright and shrunk to at most 1600 pixels on the longest side.

### Events
- Events are shown as numbered steps, starting from the chosen day.
- Each event can have a reminder. You can mark it done or delete it.
- Reminders are set again after the phone restarts and when the app starts.

### Notes
- Write, edit, search, sort and archive notes.

### Updates
| Tab | Content |
|---|---|
| Tech | Top Hacker News stories and the most starred GitHub projects created in the last week |
| Nearby | Links to the event sites TicketYetu and Madfun |
| Social | Opens WhatsApp, WhatsApp Business, Facebook, Instagram, X, Snapchat or Substack: the app if installed, otherwise the website |

The last successful result of each feed is kept for offline use. None of the feeds needs an API key.

### Settings
- **Sign in**, or for signed-in users: profile, sync, change password, sign out and delete account.
- **Backup & Restore**: explains Android's backup to your Google account.
- **Unlock with fingerprint**: asks for your fingerprint or phone PIN when the app opens, and again after a minute away. No password is stored.
- **About VisionBoard+**.

## Where your data lives

| Data | Place |
|---|---|
| Visions, events, notes, verses, profile | A database on the phone (Room, version 3) |
| Photos | The app's private storage |
| Settings, board background, feed cache | Android preferences |
| Cloud copy, only when you sign in and tap **Sync Data** | Firestore, under `users/{your id}/` |

Deleting your account also removes your Firestore data.

## Known limitations

- **Sync only uploads.** There is no button to bring the cloud copy back to a phone. The code for it exists (`pullDataFromCloud`) but nothing calls it.
- **Photos are not uploaded** to the cloud.
- **The Google sign-in button does nothing** yet.
- **The name typed at registration is not saved.** You can set it under Profile.
- **Sign-in errors show Firebase's own wording.**
- Only five Bible verses are included.
- Google's backup has a 25 MB limit per app.

## How it is built

| Part | Choice |
|---|---|
| Languages | Kotlin, with some older Java |
| Screens | Jetpack Compose with Material 3 |
| Structure | Screen, ViewModel, repository, database |
| Dependency injection | Hilt |
| Database | Room |
| Background work | WorkManager for daily notifications, AlarmManager for event reminders |
| Accounts and cloud | Firebase Authentication, Firestore, Messaging, Analytics |
| Images | Coil |
| Android versions | 8.0 (API 26) and later; targets API 34 |

### Folders

All app code is under `app/src/main/java/com/visionboard/app/`.

| Folder | Contents |
|---|---|
| `presentation/ui/screens` | One file for each main screen |
| `presentation/ui/{vision,events,notes,home,auth,components,theme}` | Parts of those screens, colours and fonts |
| `presentation/navigation` | The list of screens, moving between them, bottom bar |
| `presentation/viewmodel` | Screen state and actions |
| `presentation/lock` | Fingerprint or PIN lock |
| `presentation/share` | Pictures shared into the app |
| `domain/repository` | The one way screens read and write data |
| `domain/account`, `domain/sync` | Account deletion and syncing lists |
| `database`, `models` | Room tables, queries, migrations and data types |
| `data/local`, `data/remote` | Photos and caches; Firebase and web feeds |
| `notifications`, `workers`, `utils` | Reminders, notifications, preferences |

Other places: `app/src/test` (unit tests), `app/src/androidTest` (tests that run on a device), `app/schemas` (database history), `docs/` (icon sources and design notes).

### What happens at start-up
1. `VisionBoardApplication` creates the notification channels, sets event reminders again, loads the Bible verses on first launch and schedules the daily notifications.
2. `MainActivity` shows the lock screen if the lock is on.
3. `VisionBoardApp` shows Home if you are signed in or chose to continue without an account, and the login screen otherwise.

## Running it

1. Open the project in Android Studio and use JDK 17 or 21 for Gradle.
2. For accounts and sync, replace the placeholder `app/google-services.json` with the file from your Firebase project. In that project, enable Email/Password sign-in, create a Firestore database and limit each user to their own data:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

3. Build and check:

```
./gradlew assembleDebug testDebugUnitTest lintDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

## Changing the database

Raise `VERSION` in `AppDatabase`, add a migration, and commit the new file in `app/schemas`. There is on purpose no fallback that wipes the database: a missing migration stops the app rather than erasing data.

Running `connectedAndroidTest` uninstalls the app afterwards, which deletes its data. Do not run it on a phone you use.
