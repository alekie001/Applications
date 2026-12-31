# About VisionBoard+

VisionBoard+ is an Android app for keeping your goals in front of you. It holds a picture board of what you are working towards, your upcoming events with reminders, and your notes, with a daily motivation message and Bible verse on the home screen.

It works without an account. Signing in keeps your visions, events and notes the same on all your phones.

## What is in the app

### Home
- A greeting for the time of day, with your name if you set one in Settings.
- The day's motivation message from [ZenQuotes.io](https://zenquotes.io). The last one fetched is kept for when you are offline.
- A daily Bible verse, the same all day, from a list shipped with the app. The text is from the World English Bible, which is in the public domain.
- The Bible icon beside the verse switches it to the English Standard Version (ESV), and back. The choice is remembered. The ESV text comes from our small server; if it can't be reached, the World English Bible verse stays, with a button to try again.
- Cards that open the Vision Board, Events, Notes and Updates.
- **Build your vision** opens Canva, or Canva's website if the app is not installed.

### Vision Board
- Add a vision with a title, description, category and photo, shown as a collage. Tap one to edit it, delete it or mark it achieved.
- Show one category at a time, or only what you have achieved.
- Change the board background to a colour, a gradient or your own photo.
- Share a picture to VisionBoard+ from Canva or any other app, give it a title and it joins the board. One picture at a time; videos and PDFs are not accepted.
- Added photos are turned upright and shrunk to at most 1600 pixels on the longest side.

### Events
- Events are shown as numbered steps, starting from the chosen day.
- Tap an event to edit it, mark it done or delete it. Past events have their own view.
- Choose when to be reminded, from the time of the event to a week before, or not at all. Tapping a reminder opens Events.
- Reminders are set again after the phone restarts and when the app starts.
- Android 14 and later may deliver reminders late unless you allow exact alarms. The event editor offers this when it is needed.

### Notes
- Write, edit, search, sort, archive and delete notes.

Deleting anything asks first.

### Updates
| Tab | Content |
|---|---|
| Tech | The newest [Tech-ish](https://tech-ish.com/) articles, top Hacker News stories and the most starred GitHub projects created in the last week |
| Nearby | Links to the event sites TicketYetu and Madfun |
| Social | Opens WhatsApp, WhatsApp Business, Facebook, Instagram, X, Snapchat or Substack: the app if installed, otherwise the website |

The last successful result of each feed is kept for offline use. None of these feeds needs an API key.

### Settings
- **Sign in**, or for signed-in users: profile, sync, change password, sign out and delete account.
- **Your name**: used in the greeting on Home, with or without an account.
- **Appearance**: Light, Dark, Reading (a warm cream page with softer contrast) or Same as phone.
- **Backup & Restore**: explains Android's backup to your Google account.
- **Unlock with fingerprint**: asks for your fingerprint or phone PIN when the app opens, and again after a minute away. No password is stored. On Android 13 and later it also hides the app's picture in the recent apps list.
- **Daily Bible verse** and **Daily motivation**: switch each notification on or off. The verse in the notification is always from the World English Bible.
- **About VisionBoard+**: version, icon credit and Bible copyright notices.

## Where your data lives

| Data | Place |
|---|---|
| Visions, events, notes, profile | A database on the phone (Room, version 4) |
| Photos | The app's private storage |
| Settings, board background, feed cache | Android preferences |
| The last 25 ESV passages read | The app's cache, which Android may clear |
| Cloud copy of visions, events and notes, only when you sign in | Firestore, under `users/{your id}/` |

Deleting your account also removes your Firestore data.

## How syncing works

Syncing runs when the app opens and closes, and when you tap **Sync Data**. It compares the phone with the cloud, and the newest change to each item wins, whether that was an edit or a deletion. A deleted item leaves a small marker in the cloud, without its content, so your other phones delete it too.

If the phone's items were last synced with a different account, nothing is sent until you agree in Settings.

The rules are in `domain/sync/SyncPlan.kt`, with tests. To sync a new kind of item, extend `SyncedItem` and `ItemRepository`, then add it to the lists in `SyncService` and `UserRepository`.

## Known limitations

- **Photos are not synced.** They stay on the phone they were added on, and in its Google backup.
- **There is no Google sign-in.** It needs setting up in the Firebase console first.
- Each sync reads all of the user's items, which suits hundreds of items rather than tens of thousands.
- Google's backup has a 25 MB limit per app.
- The app is in English only.
- **The ESV is free for non-commercial use only.** Adding adverts, sales or donations to the app needs Crossway's permission first.

## How it is built

| Part | Choice |
|---|---|
| Languages | Kotlin, with some older Java |
| Screens | Jetpack Compose with Material 3 |
| Structure | Screen, ViewModel, repository, database |
| Dependency injection | Hilt |
| Database | Room |
| Background work | WorkManager for daily notifications and syncing, AlarmManager for event reminders |
| Accounts and cloud | Firebase Authentication, Firestore, Messaging, Analytics |
| Images | Coil |
| ESV Bible text | A Vercel function in `esv-server`, which keeps the API key off the phone |
| Android versions | 8.0 (API 26) and later; targets API 36 |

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
| `domain/verse` | The daily verse in either translation |
| `database`, `models` | Room tables, queries, migrations and data types |
| `data/local`, `data/remote` | Photos and caches; Firebase and web feeds |
| `notifications`, `workers`, `utils` | Reminders, notifications, preferences |

Other places: `esv-server` (the ESV server, with its own [README](esv-server/README.md)), `app/src/test` (unit tests), `app/src/androidTest` (tests that run on a device), `app/schemas` (database history), `docs/` (icon sources and design notes).

### What happens at start-up
1. `VisionBoardApplication` creates the notification channels, sets event reminders again and schedules the daily notifications.
2. `MainActivity` shows the lock screen if the lock is on.
3. `VisionBoardApp` shows Home if you are signed in or chose to continue without an account, and the login screen otherwise.

## Running it

1. Open the project in Android Studio and use JDK 17 or 21 for Gradle.
2. For accounts and sync, replace the placeholder `app/google-services.json` with the file from your Firebase project. In that project, enable Email/Password sign-in, create a Firestore database and paste [firestore.rules](firestore.rules) into its Rules tab. They limit each user to their own data.

3. Build and check:

```
./gradlew assembleDebug testDebugUnitTest lintDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

The address of the ESV server is `esvServerUrl` in `gradle.properties`.

GitHub runs the same checks, and the ESV server's tests, on every push and pull request (`.github/workflows/android.yml`).

## Making a release

1. Raise `versionCode` in `app/build.gradle`. Google Play refuses a number it has seen before.
2. Create an upload key once with `keytool`, and keep a copy somewhere safe.
3. Create `keystore.properties` in the project folder. Git ignores it.

```
storeFile=upload.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

4. Run `./gradlew bundleRelease` and upload `app/build/outputs/bundle/release/app-release.aab`.

Google Play also asks for a privacy policy at a public address, and a web page where people can ask for their account to be deleted. [PRIVACY.md](PRIVACY.md) is a starting point for both.

## Changing the database

Raise `VERSION` in `AppDatabase`, add a migration, and commit the new file in `app/schemas`. There is on purpose no fallback that wipes the database: a missing migration stops the app rather than erasing data.

Running `connectedAndroidTest` uninstalls the app afterwards, which deletes its data. Do not run it on a phone you use.
