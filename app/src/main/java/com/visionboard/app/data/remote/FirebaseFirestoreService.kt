package com.visionboard.app.data.remote

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.WriteBatch
import com.visionboard.app.domain.sync.CloudItem
import com.visionboard.app.models.DeletedItem
import com.visionboard.app.models.SyncedItem
import com.visionboard.app.models.User
import com.visionboard.app.models.toFirestoreDTO
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Everything is stored under users/{id}, which firestore.rules limits to that user. */
@Singleton
class FirebaseFirestoreService @Inject constructor() {

    private val db = FirebaseFirestore.getInstance()

    private fun userDocument(userId: String) = db.collection("users").document(userId)

    suspend fun saveUser(user: User): Result<Unit> =
        attempt { userDocument(user.id).set(user.toFirestoreDTO()).await() }

    /** Always asks the server: a half-filled offline copy would look like missing items. */
    suspend fun <T : SyncedItem> load(userId: String, collection: String, type: Class<T>): List<CloudItem<T>> =
        userDocument(userId).collection(collection).get(Source.SERVER).await().documents.mapNotNull { document ->
            val created = document.getLong("createdAt") ?: 0
            val updated = document.getLong("updatedAt") ?: 0
            if (document.getBoolean("deleted") == true) {
                return@mapNotNull CloudItem<T>(document.id, created, updated, null)
            }
            // One document that can't be read should not stop the rest.
            val item = runCatching { document.toObject(type) }.getOrNull() ?: return@mapNotNull null
            item.syncId = document.id // Early versions did not store it.
            CloudItem(document.id, created, updated, item)
        }

    suspend fun <T : SyncedItem> save(userId: String, collection: String, items: List<T>) =
        inBatches(items) { batch, item ->
            batch.set(userDocument(userId).collection(collection).document(item.syncId), item)
        }

    /** Leaves a marker with none of the content, so the user's other phones delete theirs too. */
    suspend fun markDeleted(userId: String, collection: String, items: List<DeletedItem>) =
        inBatches(items) { batch, item ->
            batch.set(
                userDocument(userId).collection(collection).document(item.syncId),
                mapOf("deleted" to true, "createdAt" to item.createdAt, "updatedAt" to item.deletedAt)
            )
        }

    suspend fun deleteUser(userId: String, collections: List<String>): Result<Unit> = attempt {
        // Deleting a document leaves its subcollections behind, so remove them first.
        for (collection in collections) {
            val documents: List<DocumentReference> =
                userDocument(userId).collection(collection).get(Source.SERVER).await().documents.map { it.reference }
            inBatches(documents) { batch, document -> batch.delete(document) }
        }
        userDocument(userId).delete().await()
    }

    private suspend fun <I> inBatches(items: List<I>, write: (WriteBatch, I) -> Unit) {
        for (group in items.chunked(BATCH_LIMIT)) {
            val batch = db.batch()
            group.forEach { write(batch, it) }
            val done: Task<Void> = batch.commit()
            done.await()
        }
    }

    private companion object {
        const val BATCH_LIMIT = 400 // Firestore allows 500.
    }
}
