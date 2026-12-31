package com.visionboard.app.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;

/** Remembers a deletion until the cloud copy has been deleted too. */
@Entity(tableName = "deleted_items", primaryKeys = { "collection", "syncId" })
public class DeletedItem {

    @NonNull
    public String collection = "";
    @NonNull
    public String syncId = "";
    public long createdAt;
    public long deletedAt;

    public static DeletedItem of(String collection, SyncedItem item) {
        DeletedItem deleted = new DeletedItem();
        deleted.collection = collection;
        deleted.syncId = item.syncId;
        deleted.createdAt = item.createdAt;
        deleted.deletedAt = System.currentTimeMillis();
        return deleted;
    }
}
