# VisionBoard+ Repository Layer Analysis

## Overview
The repository layer implements the Data Access abstraction using Room database DAOs and Kotlin repository classes. Current implementation supports local persistence with Phase 2 sync infrastructure in place.

---

## 1. Repository File Locations

### Vision Repository
- **Path**: `app/src/main/java/com/visionboard/app/domain/repository/VisionRepository.kt`
- **Type**: Kotlin data class
- **Size**: ~40 lines
- **DAO Dependency**: VisionItemDao

### Event Repository
- **Path**: `app/src/main/java/com/visionboard/app/domain/repository/EventRepository.kt`
- **Type**: Kotlin data class
- **Size**: ~40 lines
- **DAO Dependency**: EventDao

### StickyNote Repository
- **Path**: `app/src/main/java/com/visionboard/app/domain/repository/StickyNoteRepository.kt`
- **Type**: Kotlin data class
- **Size**: ~40 lines
- **DAO Dependency**: StickyNoteDao

### User Repository
- **Path**: `app/src/main/java/com/visionboard/app/domain/repository/UserRepository.kt`
- **Type**: Kotlin data class
- **Supports**: Local persistence + Firebase Firestore sync
- **DAO Dependency**: UserDao
- **Remote Dependency**: FirebaseAuthService, FirebaseFirestoreService

### Bible Verse Repository
- **Path**: `app/src/main/java/com/visionboard/app/domain/repository/BibleVerseRepository.kt`
- **Type**: Kotlin data class
- **DAO Dependency**: BibleVerseDao
- **Note**: Read-only; no sync planned

---

## 2. Repository Methods Summary

### VisionRepository Methods
```kotlin
// LiveData (async UI updates)
fun getAllVisionItems(): LiveData<List<VisionItem>>
fun getVisionItemById(id: Int): LiveData<VisionItem>

// Suspended (coroutine-based)
suspend fun getAllVisionItemsSync(): List<VisionItem>
suspend fun insertVisionItem(visionItem: VisionItem): Long
suspend fun updateVisionItem(visionItem: VisionItem)
suspend fun deleteVisionItem(visionItem: VisionItem)
suspend fun deleteVisionItemById(id: Int)
```

### EventRepository Methods
```kotlin
// LiveData (async UI updates)
fun getAllEvents(): LiveData<List<Event>>
fun getEventById(id: Int): LiveData<Event>
fun getUpcomingEvents(): LiveData<List<Event>>  // Filter: isCompleted = 0

// Suspended (coroutine-based)
suspend fun getAllEventsSync(): List<Event>
suspend fun insertEvent(event: Event): Long
suspend fun updateEvent(event: Event)
suspend fun deleteEvent(event: Event)
suspend fun deleteEventById(id: Int)
```

### StickyNoteRepository Methods
```kotlin
// LiveData (async UI updates)
fun getAllStickyNotes(): LiveData<List<StickyNote>>
fun getStickyNoteById(id: Int): LiveData<StickyNote>

// Suspended (coroutine-based)
suspend fun getAllNotesSync(): List<StickyNote>
suspend fun insertStickyNote(stickyNote: StickyNote): Long
suspend fun updateStickyNote(stickyNote: StickyNote)
suspend fun deleteStickyNote(stickyNote: StickyNote)
suspend fun deleteStickyNoteById(id: Int)
```

### UserRepository Methods
```kotlin
// LiveData
fun getCurrentUserLive(): LiveData<User>

// Suspended - Local
suspend fun getCurrentUser(): User?
suspend fun saveUserLocally(user: User)
suspend fun updateUserLocally(user: User)

// Suspended - Cloud Sync
suspend fun syncUserToCloud(user: User): Result<Unit>
suspend fun signUpWithEmail(email: String, password: String): Result<User>
// (Additional auth methods - see full file)
```

### BibleVerseRepository Methods
```kotlin
// LiveData
fun getRandomVerse(): LiveData<BibleVerse>
fun getVerseById(id: Int): LiveData<BibleVerse>
fun getVersesCount(): LiveData<Int>

// Suspended
suspend fun insertVerse(verse: BibleVerse): Long
suspend fun insertVerses(verses: List<BibleVerse>)
suspend fun getFirstVerse(): BibleVerse?
```

---

## 3. DAO Files Location & Methods

### VisionItemDao
- **Path**: `app/src/main/java/com/visionboard/app/database/VisionItemDao.java`
- **Type**: Java interface with @Dao annotation
- **Methods**:
  ```java
  @Insert
  long insert(VisionItem visionItem);
  
  @Update
  void update(VisionItem visionItem);
  
  @Delete
  void delete(VisionItem visionItem);
  
  @Query("SELECT * FROM vision_items ORDER BY createdAt DESC")
  LiveData<List<VisionItem>> getAllVisionItems();
  
  @Query("SELECT * FROM vision_items ORDER BY createdAt DESC")
  List<VisionItem> getAllVisionItemsSync();
  
  @Query("SELECT * FROM vision_items WHERE id = :id")
  LiveData<VisionItem> getVisionItemById(int id);
  
  @Query("DELETE FROM vision_items WHERE id = :id")
  void deleteById(int id);
  ```

### EventDao
- **Path**: `app/src/main/java/com/visionboard/app/database/EventDao.java`
- **Type**: Java interface with @Dao annotation
- **Methods**:
  ```java
  @Insert
  long insert(Event event);
  
  @Update
  void update(Event event);
  
  @Delete
  void delete(Event event);
  
  @Query("SELECT * FROM events ORDER BY eventTime ASC")
  LiveData<List<Event>> getAllEvents();
  
  @Query("SELECT * FROM events ORDER BY eventTime ASC")
  List<Event> getAllEventsSync();
  
  @Query("SELECT * FROM events WHERE id = :id")
  LiveData<Event> getEventById(int id);
  
  @Query("SELECT * FROM events WHERE isCompleted = 0 ORDER BY eventTime ASC")
  LiveData<List<Event>> getUpcomingEvents();
  
  @Query("DELETE FROM events WHERE id = :id")
  void deleteById(int id);
  ```

### StickyNoteDao
- **Path**: `app/src/main/java/com/visionboard/app/database/StickyNoteDao.java`
- **Type**: Java interface with @Dao annotation
- **Methods**:
  ```java
  @Insert
  long insert(StickyNote stickyNote);
  
  @Update
  void update(StickyNote stickyNote);
  
  @Delete
  void delete(StickyNote stickyNote);
  
  @Query("SELECT * FROM sticky_notes ORDER BY createdAt DESC")
  LiveData<List<StickyNote>> getAllStickyNotes();
  
  @Query("SELECT * FROM sticky_notes ORDER BY createdAt DESC")
  List<StickyNote> getAllStickyNotesSync();
  
  @Query("SELECT * FROM sticky_notes WHERE id = :id")
  LiveData<StickyNote> getStickyNoteById(int id);
  
  @Query("DELETE FROM sticky_notes WHERE id = :id")
  void deleteById(int id);
  ```

### UserDao
- **Path**: `app/src/main/java/com/visionboard/app/database/UserDao.kt`
- **Type**: Kotlin interface with @Dao annotation
- **Methods**:
  ```kotlin
  @Insert
  suspend fun insert(user: User)
  
  @Update
  suspend fun update(user: User)
  
  @Delete
  suspend fun delete(user: User)
  
  @Query("SELECT * FROM users WHERE id = :id")
  fun getUserById(id: String): LiveData<User>
  
  @Query("SELECT * FROM users LIMIT 1")
  suspend fun getCurrentUser(): User?
  
  @Query("SELECT * FROM users LIMIT 1")
  fun getCurrentUserLive(): LiveData<User>
  
  @Query("DELETE FROM users")
  suspend fun clearAll()
  ```

### BibleVerseDao
- **Path**: `app/src/main/java/com/visionboard/app/database/BibleVerseDao.java`
- **Type**: Java interface with @Dao annotation
- **Methods**:
  ```java
  @Insert
  long insert(BibleVerse bibleVerse);
  
  @Insert
  void insertAll(List<BibleVerse> verses);
  
  @Query("SELECT * FROM bible_verses ORDER BY RANDOM() LIMIT 1")
  LiveData<BibleVerse> getRandomVerse();
  
  @Query("SELECT * FROM bible_verses WHERE id = :id")
  LiveData<BibleVerse> getVerseById(int id);
  
  @Query("SELECT COUNT(*) FROM bible_verses")
  LiveData<Integer> getVersesCount();
  
  @Query("SELECT * FROM bible_verses LIMIT 1")
  BibleVerse getFirstVerse();
  ```

---

## 4. Current Sync Implementation

### Sync Architecture
- **Service**: `FirestoreSyncService` (Singleton, @Inject)
- **Path**: `app/src/main/java/com/visionboard/app/data/remote/FirestoreSyncService.kt`
- **Status**: Phase 2 implementation (Cloud sync ready)

### Sync Methods (Currently Implemented)

#### Full Sync
```kotlin
suspend fun syncAllData(userId: String): Result<SyncStatus>
```
- Syncs all data types (Visions, Events, Notes) to Firestore
- Tracks sync progress with `SyncStatus` model
- Returns items synced count and error messages
- Posts status updates via `_syncStatus: MutableLiveData<SyncStatus>`

#### Per-Entity Sync (Push to Cloud)
```kotlin
suspend fun syncVisions(userId: String): Result<Unit>
suspend fun syncEvents(userId: String): Result<Unit>
suspend fun syncNotes(userId: String): Result<Unit>
```
- Push-only; syncs local data → Firestore
- Individual error handling per entity type

#### Pull Sync (Cloud → Local)
```kotlin
suspend fun pullDataFromCloud(userId: String): Result<Unit>
```
- Downloads data from Firestore
- Inserts remotely stored items into local database
- Soft-fail strategy: continues if one entity type fails

### Sync Status Model
```kotlin
data class SyncStatus(
    val isSyncing: Boolean = false,
    val lastSyncTime: Long? = null,
    val itemsSynced: Int = 0,
    val syncError: String? = null
)
```

### Firestore Integration
- **Service**: `FirebaseFirestoreService` (injected dependency)
- **Methods Used**:
  - `saveVisions(userId, visions)` - Push visions to cloud
  - `saveEvents(userId, events)` - Push events to cloud
  - `saveNotes(userId, notes)` - Push notes to cloud
  - `getVisions(userId): Result<List<VisionItem>>` - Pull visions
  - `getEvents(userId): Result<List<Event>>` - Pull events
  - `getNotes(userId): Result<List<StickyNote>>` - Pull notes

---

## 5. Database Entity Structure & Timestamp Fields

### VisionItem Entity
```
TABLE: vision_items
Fields:
  - id: Int (PrimaryKey, autoGenerate)
  - title: String
  - description: String
  - imagePath: String (URI)
  - createdAt: Long (milliseconds, auto-set on creation)
  - updatedAt: Long (milliseconds, auto-set on creation & update)

Sync Fields: createdAt, updatedAt
```

### Event Entity
```
TABLE: events
Fields:
  - id: Int (PrimaryKey, autoGenerate)
  - title: String
  - description: String
  - eventTime: Long (timestamp for the scheduled event)
  - reminderMinutes: Int (minutes before event)
  - isCompleted: Boolean (false by default)
  - createdAt: Long (milliseconds, auto-set on creation)

Sync Fields: createdAt
Note: No updatedAt field; sync-unfriendly for incremental updates
```

### StickyNote Entity
```
TABLE: sticky_notes
Fields:
  - id: Int (PrimaryKey, autoGenerate)
  - content: String
  - color: String (hex color code)
  - xPosition: Int (canvas x position)
  - yPosition: Int (canvas y position)
  - createdAt: Long (milliseconds, auto-set on creation)
  - updatedAt: Long (milliseconds, auto-set on creation & update)

Sync Fields: createdAt, updatedAt
```

### User Entity
```
TABLE: users
Fields:
  - id: String (PrimaryKey, Firebase UID)
  - name: String
  - email: String
  - avatarUrl: String
  - createdAt: Long (milliseconds)
  - updatedAt: Long (milliseconds)
  - bio: String

Sync Fields: createdAt, updatedAt
DTO Pattern: UserFirestoreDTO for cloud serialization
```

### BibleVerse Entity
```
TABLE: bible_verses
Fields:
  - id: Int (PrimaryKey, autoGenerate)
  - book: String
  - chapter: Int
  - verse: Int
  - text: String
  - reference: String (e.g., "John 3:16")

Sync Fields: NONE (read-only reference data)
```

### Database Configuration
```
FILE: app/src/main/java/com/visionboard/app/database/AppDatabase.java

Entities: VisionItem, Event, StickyNote, BibleVerse, User
Version: 2
Schema Export: false
Migration Strategy: fallbackToDestructiveMigration()
Singleton Pattern: getInstance(Context)

DAO Accessors:
  - abstract VisionItemDao visionItemDao()
  - abstract EventDao eventDao()
  - abstract StickyNoteDao stickyNoteDao()
  - abstract BibleVerseDao bibleVerseDao()
  - abstract UserDao userDao()
```

---

## 6. Missing Sync Methods & Capabilities

### Critical Gaps
1. **No `getModifiedSince(timestamp)` methods**
   - Cannot query changes since last sync
   - Current sync is "full dump" only
   - Inefficient for large datasets

2. **No `getDeletedItems()` query**
   - Deleted items don't sync to cloud
   - No soft-delete (isDeleted flag)
   - Cannot propagate deletions to cloud

3. **No Conflict Resolution**
   - No timestamp-based merge strategy
   - No last-write-wins logic
   - Duplicates possible in pull scenario

4. **No Incremental Sync Support**
   - All DAOs lack sync metadata queries
   - No sync state tracking per item
   - No batch sync capability

5. **No Deletion Tracking**
   - Entities lack `isDeleted` or `deletedAt` fields
   - Hard delete only (cannot recover or track)
   - Cannot build deletion changelog

6. **No Sync Metadata**
   - No `syncedAt` timestamp on entities
   - Cannot determine which items synced successfully
   - No retry capability for failed items

### Event Entity Specific Gaps
- Missing `updatedAt` field (only has `createdAt`)
- Cannot track Event modifications for sync
- Difficult to handle event updates in Cloud → Local sync

### Recommended Additions for Full Sync Support
```kotlin
// Recommended DAO methods
@Query("SELECT * FROM vision_items WHERE updatedAt > :timestamp")
suspend fun getModifiedSince(timestamp: Long): List<VisionItem>

@Query("SELECT * FROM events WHERE isDeleted = 1")
suspend fun getDeletedItems(): List<Event>

@Query("SELECT id FROM vision_items WHERE syncedAt IS NULL")
suspend fun getUnsyncedIds(): List<Int>

// Recommended entity fields
data class VisionItem {
    val isDeleted: Boolean = false
    val deletedAt: Long? = null
    val syncedAt: Long? = null
}
```

---

## 7. Architecture Summary

### Design Pattern
- **Layer**: Clean Architecture Data Access layer
- **Pattern**: Repository + DAO (Room abstraction)
- **Dependency Injection**: Hilt
- **Async Strategy**: LiveData + Coroutines (suspend functions)
- **Local DB**: Room (SQLite)
- **Remote Backend**: Firebase Firestore (Phase 2)

### Data Flow
```
UI (ViewModel) 
  → Repository (Kotlin)
    → DAO (Room queries)
      → Local Database (SQLite)
         ↔ FirestoreSyncService (on demand)
            → FirebaseFirestoreService
               → Firestore Cloud
```

### Strengths
✅ Clean separation of concerns
✅ Room-based type-safe queries
✅ LiveData integration for reactive UI updates
✅ Coroutine-based async operations
✅ Per-entity repositories (scalable)
✅ Basic sync infrastructure in place
✅ Hilt DI for testability

### Weaknesses
❌ No incremental sync queries
❌ No soft-delete or deletion tracking
❌ Event entity missing `updatedAt` field
❌ Full-dump sync only (not efficient)
❌ No conflict resolution strategy
❌ No sync metadata on entities
❌ No batch operations in DAOs
❌ No offline queue for changes

---

## File Cross-Reference

| Component | File Path | Type |
|-----------|-----------|------|
| VisionRepository | domain/repository/VisionRepository.kt | Kotlin |
| EventRepository | domain/repository/EventRepository.kt | Kotlin |
| StickyNoteRepository | domain/repository/StickyNoteRepository.kt | Kotlin |
| UserRepository | domain/repository/UserRepository.kt | Kotlin |
| BibleVerseRepository | domain/repository/BibleVerseRepository.kt | Kotlin |
| VisionItemDao | database/VisionItemDao.java | Java DAO |
| EventDao | database/EventDao.java | Java DAO |
| StickyNoteDao | database/StickyNoteDao.java | Java DAO |
| UserDao | database/UserDao.kt | Kotlin DAO |
| BibleVerseDao | database/BibleVerseDao.java | Java DAO |
| VisionItem | models/VisionItem.java | Entity |
| Event | models/Event.java | Entity |
| StickyNote | models/StickyNote.java | Entity |
| User | models/User.kt | Entity |
| BibleVerse | models/BibleVerse.java | Entity |
| AppDatabase | database/AppDatabase.java | DB Config |
| FirestoreSyncService | data/remote/FirestoreSyncService.kt | Sync Service |

---

## Conclusions

The VisionBoard+ repository layer is well-structured and follows clean architecture principles. Phase 1 provides solid local persistence with comprehensive CRUD operations via repositories and DAOs. Phase 2 infrastructure (FirestoreSyncService) is present but implements only basic full-dump sync.

**For production data sync**, consider implementing:
1. Timestamp-based incremental queries (getModifiedSince)
2. Soft-delete tracking (isDeleted, deletedAt fields)
3. Sync state tracking (syncedAt, isSynced fields)
4. Conflict resolution strategy
5. Event entity update fix (add updatedAt field)
