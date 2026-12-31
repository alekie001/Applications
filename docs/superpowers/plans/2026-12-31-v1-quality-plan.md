# VisionBoard+ v1 quality plan

Written 2026-12-31 after reading all of the app's code and checking it against Google Play's
current rules, Google's reference app (Now in Android) and other vision board apps.

## What the review found

| # | Finding | Effect | Phase |
|---|---|---|---|
| 1 | Visions cannot be edited or deleted; events cannot be edited | Mistakes are permanent | 1 |
| 2 | Events more than two days old never appear | They cannot be seen or deleted | 1 |
| 3 | Notes and events are deleted on one tap, with no question | Easy to lose data | 1 |
| 4 | Text typed in a dialog is lost when the screen rotates | Lost work | 1 |
| 5 | Every event reminds 15 minutes before, with no choice | Not useful for big events | 1 |
| 6 | No categories and no way to mark a vision achieved, which other apps offer | Behind the market | 1 |
| 7 | Sync only uploads, and numbers items per phone | A new phone gets nothing back; two phones overwrite each other | 2 |
| 8 | Deleted items stay in the cloud | Deleted data is kept | 2 |
| 9 | After a second person signs in, the first person's items go to their account | Private data leaks | 2 |
| 10 | The name typed at registration is dropped, the Google button does nothing, and there is no "forgot password" | Broken sign-in | 2 |
| 11 | Targets API 34. Google Play has required 36 for new apps and updates since 31 August 2026 | Cannot be published | 3 |
| 12 | Daily notifications fire on first launch, say nothing useful and cannot be switched off | Annoying; uninstalls | 3 |
| 13 | Tapping a notification always opens Home | Reminder leads nowhere | 3 |
| 14 | The daily verse changes on every visit, there are only five, and some match the copyrighted NIV text | Not daily; licensing risk | 3 |
| 15 | The push token is written to the log; the recent-apps picture shows a locked app | Privacy | 3 |
| 16 | White text on the bright green, and colour buttons a screen reader cannot name | Hard to read or use | 3 |
| 17 | Release builds are not shrunk or signed; no automatic checks; Firestore rules and privacy policy are not in the project | Not ready to publish | 4 |

## Phases

**1. Create, edit and delete everywhere.** One editor for each kind of item, used for adding and
editing. Every delete asks first. Deleting a vision deletes its photo. Past events get their own view.
Visions get a category, a filter and "achieved".

**2. Accounts and two-way sync.** Every item gets an id that is unique across phones. Syncing merges
both sides: the newest edit wins, and deletions carry over. It runs when the app opens and closes.
Items that belonged to another account are never sent without asking.

**3. Current Android, notifications, accessibility.** Target API 36 with edge-to-edge screens, update
the libraries, and fix findings 12 to 16.

**4. Ready to publish.** Shrunk, signable release build; automatic build and tests on GitHub; Firestore
rules and privacy policy in the project; updated ABOUT.md.

## Choices made

- Delete asks for confirmation rather than offering undo, so a deleted photo can be removed at once.
- Sync reads the whole collection each time. That is simple and right for hundreds of items; tens of
  thousands would need a "changed since" query.
- Photos are not uploaded. That needs Firebase Storage, which needs a paid Firebase plan.
- The Google button is removed until Google sign-in is set up in the Firebase console.

## Later

Photo sync, Google sign-in, a home screen widget, target dates, translations.
