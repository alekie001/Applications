package com.visionboard.app.domain.repository

import androidx.lifecycle.LiveData
import com.visionboard.app.data.local.ImageStore
import com.visionboard.app.database.AppDatabase
import com.visionboard.app.database.ItemDao
import com.visionboard.app.models.DeletedItem
import com.visionboard.app.models.Event
import com.visionboard.app.models.StickyNote
import com.visionboard.app.models.SyncedItem
import com.visionboard.app.models.VisionItem
import com.visionboard.app.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads and writes one kind of item. A new kind needs a table, a subclass here and a line in
 * SyncService. [collection] is its name in the cloud.
 */
abstract class ItemRepository<T : SyncedItem>(
    protected val database: AppDatabase,
    protected val dao: ItemDao<T>,
    val collection: String,
    val type: Class<T>
) {
    abstract val all: LiveData<List<T>>

    /** Runs after an item was saved, by a person or by sync. */
    protected open fun onSaved(item: T) {}

    /** Runs after an item was removed, by a person or by sync. */
    protected open fun onRemoved(item: T) {}

    suspend fun add(item: T) = withContext(Dispatchers.IO) {
        item.id = dao.insert(item).toInt()
        onSaved(item)
    }

    suspend fun update(item: T) = withContext(Dispatchers.IO) {
        item.updatedAt = System.currentTimeMillis()
        dao.update(item)
        onSaved(item)
    }

    /** Removes the item and remembers it, so the next sync removes the cloud copy. */
    suspend fun delete(item: T) = withContext(Dispatchers.IO) {
        database.runInTransaction {
            dao.delete(item)
            database.deletedItemDao().insert(DeletedItem.of(collection, item))
        }
        onRemoved(item)
    }

    // For sync. These run on its background thread, inside its transaction.

    fun allNow(): List<T> = dao.allNow

    fun deletionsNow(): List<DeletedItem> = database.deletedItemDao().getAll(collection)

    fun saveNow(items: List<T>) = items.forEach(dao::upsert)

    fun removeNow(items: List<T>) = items.forEach(dao::delete)

    fun forgetDeletions(items: List<DeletedItem>) = database.deletedItemDao().delete(items)

    /** Called once sync's transaction has finished. [saved] items are read again for their new ids. */
    fun afterSync(saved: List<T>, removed: List<T>) {
        val ids = saved.mapTo(HashSet()) { it.syncId }
        if (ids.isNotEmpty()) allNow().filter { it.syncId in ids }.forEach(::onSaved)
        removed.forEach(::onRemoved)
    }

    /** Keeps what belongs to this phone when [cloud]'s version replaces [local]. */
    open fun adopt(cloud: T, local: T?): T = cloud.also { it.id = local?.id ?: 0 }

    /** The fields to upload. */
    open fun toCloud(item: T): T = item
}

@Singleton
class VisionRepository @Inject constructor(database: AppDatabase) :
    ItemRepository<VisionItem>(database, database.visionItemDao(), "visions", VisionItem::class.java) {

    override val all: LiveData<List<VisionItem>> = database.visionItemDao().getAll()

    override fun onRemoved(item: VisionItem) = ImageStore.delete(item.imagePath)

    // Photos stay on the phone they were added on: only this phone can open its own files.
    override fun adopt(cloud: VisionItem, local: VisionItem?) =
        super.adopt(cloud, local).also { it.imagePath = local?.imagePath.orEmpty() }

    override fun toCloud(item: VisionItem) = VisionItem(item.title, item.description, "").also {
        it.id = item.id
        it.syncId = item.syncId
        it.category = item.category
        it.achieved = item.achieved
        it.createdAt = item.createdAt
        it.updatedAt = item.updatedAt
    }
}

@Singleton
class EventRepository @Inject constructor(
    database: AppDatabase,
    private val reminders: ReminderScheduler
) : ItemRepository<Event>(database, database.eventDao(), "events", Event::class.java) {

    override val all: LiveData<List<Event>> = database.eventDao().getAll()

    override fun onSaved(item: Event) {
        reminders.cancel(item.id)
        if (!item.isCompleted) reminders.schedule(item)
    }

    override fun onRemoved(item: Event) = reminders.cancel(item.id)
}

@Singleton
class StickyNoteRepository @Inject constructor(database: AppDatabase) :
    ItemRepository<StickyNote>(database, database.stickyNoteDao(), "notes", StickyNote::class.java) {

    override val all: LiveData<List<StickyNote>> = database.stickyNoteDao().getAll()
}
