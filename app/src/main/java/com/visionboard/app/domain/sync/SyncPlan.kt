package com.visionboard.app.domain.sync

import com.visionboard.app.models.DeletedItem
import com.visionboard.app.models.SyncedItem

/** One cloud document. [item] is null when the item was deleted, at [updatedAt]. */
class CloudItem<T>(val syncId: String, val createdAt: Long, val updatedAt: Long, val item: T?)

class SyncPlan<T>(
    val save: List<T>,
    val remove: List<T>,
    val upload: List<T>,
    val deleteFromCloud: List<DeletedItem>
)

/**
 * Compares this phone with the cloud and decides what each side needs. The newest change wins,
 * whether it is an edit or a deletion.
 *
 * Early versions numbered items per phone, so two different items can share a [SyncedItem.syncId].
 * Their creation times differ: then the local one gets a [newId] and both are kept.
 */
fun <T : SyncedItem> planSync(
    local: List<T>,
    deletions: List<DeletedItem>,
    cloud: List<CloudItem<T>>,
    adopt: (cloud: T, local: T?) -> T,
    newId: () -> String
): SyncPlan<T> {
    val save = mutableListOf<T>()
    val remove = mutableListOf<T>()
    val upload = mutableListOf<T>()
    val deleteFromCloud = mutableListOf<DeletedItem>()

    val cloudById = cloud.associateBy { it.syncId }
    val matched = HashSet<String>()

    for (item in local) {
        val other = cloudById[item.syncId]
        val theirs = other?.item
        when {
            other == null -> upload += item
            other.createdAt != item.createdAt -> {
                item.syncId = newId()
                save += item
                upload += item
            }
            else -> {
                matched += item.syncId
                when {
                    theirs == null && other.updatedAt >= item.updatedAt -> remove += item
                    theirs != null && other.updatedAt > item.updatedAt -> save += adopt(theirs, item)
                    theirs == null || other.updatedAt < item.updatedAt -> upload += item
                }
            }
        }
    }

    val deletedById = deletions.associateBy { it.syncId }
    for (other in cloud) {
        val theirs = other.item ?: continue
        if (other.syncId in matched) continue
        val deletion = deletedById[other.syncId]?.takeIf { it.createdAt == other.createdAt }
        if (deletion != null && deletion.deletedAt >= other.updatedAt) deleteFromCloud += deletion
        else save += adopt(theirs, null)
    }
    return SyncPlan(save, remove, upload, deleteFromCloud)
}
