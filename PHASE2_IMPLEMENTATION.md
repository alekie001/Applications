# VisionBoard+ Phase 2: Cloud Integration & Authentication

## Overview
Phase 2 adds Firebase-powered cloud synchronization and user authentication to VisionBoard+. Users can sign up, sign in, backup their data to the cloud, and sync across devices.

## What's New in Phase 2

### 1. User Authentication
- **Email/Password signup and signin** via Firebase Auth
- **Google Sign-In** integration for quick authentication
- **Password reset** functionality
- **Secure local user session** storage

### 2. Cloud Data Sync
- **Firestore integration** for cloud database
- **Offline-first approach** - local database always available
- **Manual sync** triggered from Settings
- **Image upload** to Firebase Storage for profile and vision items

### 3. Settings Screen
- User profile management
- Account settings (sync, security, profile)
- Data backup & restore
- Sign out and delete account options
- Privacy policy and terms links

### 4. Firebase Services
- **FirebaseAuthService** - Authentication operations
- **FirebaseFirestoreService** - Cloud data operations
- **FirebaseStorageService** - Image upload/download
- **FirestoreSyncService** - Synchronization logic

## Project Structure

```
com.visionboard.app
├── data/remote/
│   ├── FirebaseAuthService.kt
│   ├── FirebaseFirestoreService.kt
│   ├── FirebaseStorageService.kt
│   └── FirestoreSyncService.kt
├── domain/repository/
│   ├── UserRepository.kt (new)
│   ├── VisionRepository.kt (updated)
│   ├── EventRepository.kt (updated)
│   └── StickyNoteRepository.kt (updated)
├── database/
│   ├── UserDao.kt (new)
│   ├── AppDatabase.java (updated)
│   └── *Dao.java (updated with sync methods)
├── models/
│   ├── User.kt (new)
│   ├── AuthModels.kt (new)
│   └── *Item.kt (existing)
├── presentation/
│   ├── viewmodel/
│   │   ├── AuthViewModel.kt (new)
│   │   └── *ViewModel.kt (existing)
│   └── ui/
│       └── screens/
│           ├── AuthScreens.kt (new)
│           ├── SettingsScreen.kt (new)
│           └── *Screen.kt (existing)
└── di/
    └── DatabaseModule.kt (updated)
```

## Firebase Setup Requirements

### 1. Google Services Configuration
Add `google-services.json` to `app/` directory (obtained from Firebase Console):
- Project ID
- API key
- App ID
- Auth domain

### 2. Firestore Database Rules (Development)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid} {
      allow read, write: if request.auth.uid == uid;
      match /{document=**} {
        allow read, write: if request.auth.uid == uid;
      }
    }
  }
}
```

### 3. Storage Rules (Development)
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /users/{uid}/{allPaths=**} {
      allow read, write: if request.auth.uid == uid;
    }
  }
}
```

## Authentication Flow

### Sign Up
```
User Input (Email, Password, Name)
    ↓
AuthViewModel.signUpWithEmail()
    ↓
UserRepository.signUpWithEmail()
    ↓
[Parallel]
├─ FirebaseAuthService.signUpWithEmail() → Firebase Auth
└─ Save User to Room (UserDao)
    ↓
Sync to Firestore (optional)
    ↓
Navigate to Home Screen
```

### Sign In
```
User Input (Email, Password)
    ↓
AuthViewModel.signInWithEmail()
    ↓
UserRepository.signInWithEmail()
    ↓
FirebaseAuthService.signInWithEmail() → Firebase Auth
    ↓
Load User Data & Save Locally
    ↓
Navigate to Home Screen
```

### Google Sign-In
```
User Click Google Button
    ↓
Google Sign-In Dialog
    ↓
UserRepository.signInWithGoogle(idToken)
    ↓
FirebaseAuthService.signInWithGoogle()
    ↓
Save User to Room & Firestore
    ↓
Navigate to Home Screen
```

## Data Sync Architecture

### Push Sync (Local → Cloud)
```
User triggers "Sync Data" from Settings
    ↓
FirestoreSyncService.syncAllData(userId)
    ↓
[Parallel Tasks]
├─ VisionRepository.getAllVisionItemsSync()
│   ↓
│   FirebaseFirestoreService.saveVisions()
├─ EventRepository.getAllEventsSync()
│   ↓
│   FirebaseFirestoreService.saveEvents()
└─ StickyNoteRepository.getAllNotesSync()
    ↓
    FirebaseFirestoreService.saveNotes()
    ↓
SyncStatus Updated (itemsSynced, lastSyncTime)
```

### Pull Sync (Cloud → Local)
```
FirestoreSyncService.pullDataFromCloud(userId)
    ↓
[Parallel Pulls]
├─ FirebaseFirestoreService.getVisions()
│   ↓
│   Insert into VisionRepository
├─ FirebaseFirestoreService.getEvents()
│   ↓
│   Insert into EventRepository
└─ FirebaseFirestoreService.getNotes()
    ↓
    Insert into StickyNoteRepository
    ↓
Local Database Updated
```

## API Reference

### AuthViewModel
```kotlin
// Authentication operations
fun signUpWithEmail(email: String, password: String)
fun signInWithEmail(email: String, password: String)
fun signInWithGoogle(idToken: String)
fun signOut()
fun deleteAccount()
fun clearError()

// State observation
val authState: LiveData<AuthState>
val isSignedIn: LiveData<Boolean>
```

### UserRepository
```kotlin
// User operations
fun getCurrentUserLive(): LiveData<User>
suspend fun getCurrentUser(): User?
suspend fun saveUserLocally(user: User)
suspend fun updateUserLocally(user: User)
suspend fun syncUserToCloud(user: User): Result<Unit>

// Authentication
suspend fun signUpWithEmail(email: String, password: String): Result<User>
suspend fun signInWithEmail(email: String, password: String): Result<User>
suspend fun signInWithGoogle(idToken: String): Result<User>
suspend fun signOut(): Result<Unit>
suspend fun deleteAccount(): Result<Unit>
```

### FirestoreSyncService
```kotlin
// Sync operations
suspend fun syncAllData(userId: String): Result<SyncStatus>
suspend fun syncVisions(userId: String): Result<Unit>
suspend fun syncEvents(userId: String): Result<Unit>
suspend fun syncNotes(userId: String): Result<Unit>
suspend fun pullDataFromCloud(userId: String): Result<Unit>

// State observation
val syncStatus: LiveData<SyncStatus>
```

## UI Components

### AuthScreens.kt
- **LoginScreen** - Email/password login + Google Sign-In button
- **SignUpScreen** - Registration form with validation
- Both screens include error display and loading states

### SettingsScreen.kt
- Account section (Profile, Sync, Security)
- App section (Backup, About, Privacy, Terms)
- Danger zone (Sign Out, Delete Account)
- Responsive layout with scrolling

## Data Models

### User (Room Entity)
```kotlin
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val bio: String = ""
)
```

### UserFirestoreDTO
```kotlin
data class UserFirestoreDTO(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val bio: String = "",
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)
```

### AuthState
```kotlin
data class AuthState(
    val isAuthenticated: Boolean = false,
    val user: User? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
```

### SyncStatus
```kotlin
data class SyncStatus(
    val isSyncing: Boolean = false,
    val lastSyncTime: Long? = null,
    val syncError: String? = null,
    val itemsSynced: Int = 0
)
```

## Integration Checklist

- [ ] Add `google-services.json` to app directory
- [ ] Configure Firestore rules in Firebase Console
- [ ] Configure Storage rules in Firebase Console
- [ ] Update NavGraph to include auth screens
- [ ] Add splash screen with auth check
- [ ] Test email signup flow
- [ ] Test email signin flow
- [ ] Test Google Sign-In flow
- [ ] Test data sync (push)
- [ ] Test data pull from cloud
- [ ] Test offline functionality
- [ ] Test sign out flow
- [ ] Test delete account flow

## Migration from Phase 1

For existing Phase 1 users:
1. On first login post-Phase 2, show "Migrate Data?" dialog
2. If yes, automatically sync all local data to Firestore
3. If no, keep data local only
4. Allow retry from Settings → Sync Data

## Security Considerations

### Authentication
- Firebase Auth handles password hashing
- Google Sign-In uses OAuth 2.0
- Session stored securely in Android Keystore (via Hilt)

### Data Storage
- Firestore rules restrict access to own data only
- Storage rules restrict file access to own folder
- Local database unencrypted (standard Android practice)

### Sensitive Data
- Passwords: Never stored locally, handled by Firebase
- Tokens: Managed by Firebase SDK
- User ID: Stored locally for current user context

## Troubleshooting

### Firebase Initialization Issues
- Verify `google-services.json` is in `app/` directory
- Check Firebase project ID matches
- Ensure Firebase API keys are enabled

### Sync Failures
- Check Firestore rules allow user's UID
- Verify internet connectivity
- Check Firebase quota limits
- Review error message in SyncStatus

### Authentication Errors
- Email already exists → suggest sign in
- Invalid password → show password requirements
- Network error → retry with exponential backoff
- Google sign-in failure → check Google Play Services

## Performance Optimization

### Sync Strategy
- Batch write operations to Firestore
- Limit sync to < 100 items per collection
- Cache last sync timestamp to avoid re-syncing
- Implement background sync with WorkManager (future)

### Network Efficiency
- Compress images before upload
- Paginate large result sets
- Cache Firestore documents locally
- Use RTD updates for real-time sync (future)

## Future Enhancements

### Phase 2 Extensions
1. **Real-time sync** using Firestore listeners
2. **Conflict resolution** for concurrent edits
3. **Push notifications** for events and reminders
4. **Sharing** vision boards with other users
5. **Comments** on vision items
6. **Collaborative boards** with permissions

### Phase 3 Possibilities
1. Social features (follow, comments)
2. Community vision boards
3. AI-powered goal suggestions
4. Integration with calendar apps
5. Smart notifications based on time/location

## Support & Maintenance

For issues or questions:
1. Check Firebase Console for errors
2. Review Firestore rules
3. Verify network connectivity
4. Check Android logcat for crashes
5. Review error messages in SyncStatus

## Version History

### Phase 2.0 (Current)
- Firebase Auth (email/password + Google)
- Firestore sync (visions, events, notes)
- Firebase Storage (image upload)
- Settings screen with account management
- Cloud sync service with offline-first approach

### Phase 1.x (Prior)
- Local Room database
- MVVM architecture
- 4 main screens (Home, Vision, Events, Notes)
- Design system with Material 3
- Navigation with bottom tabs
