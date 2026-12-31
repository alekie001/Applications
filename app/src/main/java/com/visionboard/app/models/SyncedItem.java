package com.visionboard.app.models;

import androidx.annotation.NonNull;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.UUID;

/** What every item that can be synced has in common. */
public abstract class SyncedItem implements Serializable {

    /** This phone's own number for the item. Never use it to match items between phones. */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** The same on every phone. */
    @NonNull
    public String syncId = UUID.randomUUID().toString();

    public long createdAt;
    public long updatedAt;
}
