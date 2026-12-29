package com.visionboard.app.domain.sync

/**
 * Uploads one collection's changes. The checkpoint only moves after a successful upload,
 * and moves to when the sync started so edits made during it are picked up next time.
 */
suspend fun <T> syncSince(
    since: Long,
    startedAt: Long,
    load: suspend (Long) -> List<T>,
    save: suspend (List<T>) -> Result<Unit>,
    advance: (Long) -> Unit
): Int {
    val items = load(since)
    if (items.isNotEmpty()) save(items).getOrThrow()
    advance(startedAt)
    return items.size
}
