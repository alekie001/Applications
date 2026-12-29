package com.visionboard.app.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.visionboard.app.models.UserFirestoreDTO
import com.visionboard.app.models.User
import com.visionboard.app.models.VisionItem
import com.visionboard.app.models.Event
import com.visionboard.app.models.StickyNote
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseFirestoreService @Inject constructor() {
    
    private val db = FirebaseFirestore.getInstance()
    
    // User operations
    suspend fun saveUser(user: User): Result<Unit> = try {
        val userDTO = UserFirestoreDTO(
            id = user.id,
            name = user.name,
            email = user.email,
            avatarUrl = user.avatarUrl,
            bio = user.bio,
            createdAt = user.createdAt,
            updatedAt = user.updatedAt
        )
        db.collection("users")
            .document(user.id)
            .set(userDTO)
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun getUser(userId: String): Result<User> = try {
        val documentSnapshot = db.collection("users")
            .document(userId)
            .get()
            .await()
        
        val userDTO = documentSnapshot.toObject(UserFirestoreDTO::class.java)
        if (userDTO != null) {
            Result.success(userDTO.toUser())
        } else {
            Result.failure(Exception("User not found"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // Vision items sync
    suspend fun saveVisions(userId: String, visions: List<VisionItem>): Result<Unit> = try {
        for (vision in visions) {
            db.collection("users")
                .document(userId)
                .collection("visions")
                .document(vision.id.toString())
                .set(vision)
                .await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun getVisions(userId: String): Result<List<VisionItem>> = try {
        val snapshot = db.collection("users")
            .document(userId)
            .collection("visions")
            .get()
            .await()
        
        val visions = snapshot.documents.mapNotNull { it.toObject(VisionItem::class.java) }
        Result.success(visions)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // Events sync
    suspend fun saveEvents(userId: String, events: List<Event>): Result<Unit> = try {
        for (event in events) {
            db.collection("users")
                .document(userId)
                .collection("events")
                .document(event.id.toString())
                .set(event)
                .await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun getEvents(userId: String): Result<List<Event>> = try {
        val snapshot = db.collection("users")
            .document(userId)
            .collection("events")
            .get()
            .await()
        
        val events = snapshot.documents.mapNotNull { it.toObject(Event::class.java) }
        Result.success(events)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // Sticky notes sync
    suspend fun saveNotes(userId: String, notes: List<StickyNote>): Result<Unit> = try {
        for (note in notes) {
            db.collection("users")
                .document(userId)
                .collection("notes")
                .document(note.id.toString())
                .set(note)
                .await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun getNotes(userId: String): Result<List<StickyNote>> = try {
        val snapshot = db.collection("users")
            .document(userId)
            .collection("notes")
            .get()
            .await()
        
        val notes = snapshot.documents.mapNotNull { it.toObject(StickyNote::class.java) }
        Result.success(notes)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // Delete operations
    suspend fun deleteUser(userId: String): Result<Unit> = try {
        val userDocument = db.collection("users").document(userId)
        // Deleting a document leaves its subcollections behind, so remove them first.
        for (collection in listOf("visions", "events", "notes")) {
            for (item in userDocument.collection(collection).get().await().documents) {
                item.reference.delete().await()
            }
        }
        userDocument.delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
