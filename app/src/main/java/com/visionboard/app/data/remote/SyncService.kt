package com.visionboard.app.data.remote

import android.content.Context
import com.visionboard.app.database.AppDatabase
import com.visionboard.app.domain.repository.EventRepository
import com.visionboard.app.domain.repository.ItemRepository
import com.visionboard.app.domain.repository.StickyNoteRepository
import com.visionboard.app.domain.repository.VisionRepository
import com.visionboard.app.domain.sync.SyncPlan
import com.visionboard.app.domain.sync.planSync
import com.visionboard.app.models.SyncedItem
import com.visionboard.app.utils.PreferenceManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.Callable
import javax.inject.Inject
import javax.inject.Singleton

/** Thrown when this phone's items were last synced with a different account. */
class OtherAccountException : Exception()

/** Keeps this phone and the signed-in account's cloud copy the same. */
@Singleton
class SyncService @Inject constructor(
    @ApplicationContext context: Context,
    private val database: AppDatabase,
    private val cloud: FirebaseFirestoreService,
    private val auth: FirebaseAuthService,
    visions: VisionRepository,
    events: EventRepository,
    notes: StickyNoteRepository
) {
    private val preferences = PreferenceManager(context)
    private val repositories = listOf<ItemRepository<*>>(visions, events, notes)
    private val running = Mutex()

    /** True while this phone's items belong to another account, so nothing syncs until the user agrees. */
    fun needsPermission(): Boolean = preferences.syncOwner.let { it != null && it != auth.currentUserId }

    /**
     * Syncs everything and returns how many items changed on either side. Items belonging to
     * another account are only added to this one when [mergeAccounts] says the user agreed.
     */
    suspend fun sync(mergeAccounts: Boolean = false): Result<Int> = attemptFor {
        withContext(Dispatchers.IO) {
            running.withLock {
                val userId = auth.currentUserId ?: throw IllegalStateException("Sign in to sync")
                if (needsPermission() && !mergeAccounts) throw OtherAccountException()
                preferences.syncOwner = userId
                repositories.sumOf { syncOne(userId, it) }.also {
                    preferences.lastSync = System.currentTimeMillis()
                }
            }
        }
    }

    private suspend fun <T : SyncedItem> syncOne(userId: String, repository: ItemRepository<T>): Int {
        val inCloud = cloud.load(userId, repository.collection, repository.type)

        // Read, compare and write in one go, so an edit made meanwhile is never overwritten.
        val (plan, deletions) = database.runInTransaction(Callable {
            val deletions = repository.deletionsNow()
            val plan: SyncPlan<T> = planSync(
                repository.allNow(), deletions, inCloud, repository::adopt
            ) { UUID.randomUUID().toString() }
            repository.saveNow(plan.save)
            repository.removeNow(plan.remove)
            plan to deletions
        })
        repository.afterSync(plan.save, plan.remove)

        cloud.save(userId, repository.collection, plan.upload.map(repository::toCloud))
        cloud.markDeleted(userId, repository.collection, plan.deleteFromCloud)
        repository.forgetDeletions(deletions)
        return plan.save.size + plan.remove.size + plan.upload.size + plan.deleteFromCloud.size
    }
}
