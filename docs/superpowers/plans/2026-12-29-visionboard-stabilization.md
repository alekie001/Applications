# VisionBoard+ Stabilization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:executing-plans. Steps use checkbox syntax.

**Goal:** A build that passes, where the existing features work end to end on a device.

**Architecture:** No new architecture. Fix the Compose app in place; logic that needs tests goes into small pure Kotlin units.

**Tech Stack:** Kotlin 1.9.24, AGP 8.13.2, Gradle 8.13, JDK 21, Compose, Room, Hilt, Firebase.

**Spec:** The project overview review of 2026-12-29 (problem list and suggested order).

## Global Constraints
- minSdk 26, targetSdk/compileSdk 34. No new runtime dependencies.
- Build with `JAVA_HOME=/c/Users/Admin/.jdks/jbr-21.0.11`.
- Work on branch `stabilize`; one commit per task. `.idea/` changes are never committed.

## Review Focus
- Restart after adding an image: the image still shows (Task 4).
- Event time or reminder time already past: no alarm, no immediate notification (Task 7).
- Exact-alarm permission not granted: reminder still fires, inexactly (Task 7).
- Upload fails mid-sync: reported as an error, checkpoint not advanced (Task 8).
- Account deletion needs a recent login: nothing is deleted, user is told why (Task 6).

## Tasks

### Task 1: Checkpoint the current work
- [x] Unstage the doc deletions (files are identical to HEAD), branch `stabilize`, commit the four modified Compose files and `AddItemDialogs.kt`.

### Task 2: Restore the build
**Files:** `gradle/wrapper/gradle-wrapper.properties`, `build.gradle`
- [x] Set the wrapper to `gradle-8.13-bin.zip`.
- [x] Run `./gradlew assembleDebug testDebugUnitTest`; fix whatever else fails. Expected: `BUILD SUCCESSFUL`.

### Task 3: Bottom bar placement and selection
**Files:** `presentation/ui/VisionBoardApp.kt`, `presentation/navigation/BottomNavigation.kt`
- [x] `BottomNavigation(currentRoute, onNavigate, modifier: Modifier = Modifier)`; align `Alignment.BottomCenter`.
- [x] Derive the selected route from `navController.currentBackStackEntryAsState()`.

### Task 4: Keep vision images
**Files:** create `data/local/ImageStore.kt`, test `ImageStoreTest.kt`; modify `AddItemDialogs.kt`
**Produces:** `ImageStore.copyInto(input: InputStream, dir: File): File`
- [x] Test first: copied bytes equal the source; two copies get different names; a failing stream leaves no file behind.
- [x] Implement; the dialog copies the picked image into `filesDir/vision_images` off the main thread and saves the `file://` URI.

### Task 5: Guest mode and login
**Files:** `VisionBoardApp.kt`, `NavGraph.kt`, `AuthScreens.kt`, `SettingsScreen.kt` (source: `gradle/files2/`)
- [x] Merge the stage 2 patch, keeping Task 3's changes. Signed out shows Login with "Continue without an account"; Settings "Sign In" returns there.

### Task 6: Real account deletion
**Files:** `FirebaseAuthService.kt`, `FirebaseFirestoreService.kt`, `domain/repository/UserRepository.kt`, `SettingsScreen.kt`
**Produces:** `FirebaseAuthService.deleteCurrentUser(): Result<Unit>`, `FirebaseAuthService.requiresRecentLogin(): Boolean`
- [x] Order: check recent login, delete `visions`/`events`/`notes` documents, user document, Auth user, local row. Any failure stops and is returned.
- [x] Confirmation dialog before deleting.

### Task 7: Event reminders
**Files:** create `notifications/ReminderScheduler.kt`, `notifications/BootReceiver.kt`, test `ReminderTimeTest.kt`; modify `EventsViewModel.kt`, `AndroidManifest.xml`
**Produces:** `reminderTriggerAt(eventTime: Long, reminderMinutes: Int, now: Long): Long?`; `ReminderScheduler.schedule(event: Event)`, `cancel(eventId: Int)`
- [x] Test first: future event returns `eventTime - minutes`; reminder time past but event future returns `now`; past event returns `null`.
- [x] Schedule on add, cancel on complete and delete, reschedule on boot. Alarm request code is the event id. Fall back to `setAndAllowWhileIdle` without exact-alarm permission.

### Task 8: Sync correctness (stays unconnected until Firebase is real)
**Files:** `FirestoreSyncService.kt`, `IncrementalSyncService.kt`, the three DAOs, the four models, `EventsViewModel.kt`
- [x] A failed `Result` from any save is an error and does not advance its checkpoint.
- [x] Set `updatedAt` on every update.
- [x] Pull uses an upsert (`OnConflictStrategy.REPLACE`); models get no-argument constructors for Firestore.

### Task 9: Remove legacy code and old docs (needs the owner's go-ahead)
- [ ] Delete the unused Fragment code, patch folders and phase reports; move the verse worker to the Kotlin repository.

## Needs the owner
A real `google-services.json` and Firestore security rules. Sign-in and sync cannot be verified without them.
