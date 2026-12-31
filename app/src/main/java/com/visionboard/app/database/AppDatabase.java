package com.visionboard.app.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.visionboard.app.models.DeletedItem;
import com.visionboard.app.models.Event;
import com.visionboard.app.models.StickyNote;
import com.visionboard.app.models.User;
import com.visionboard.app.models.VisionItem;

@Database(entities = { VisionItem.class, Event.class, StickyNote.class, DeletedItem.class,
        User.class }, version = AppDatabase.VERSION)
public abstract class AppDatabase extends RoomDatabase {

    static final int VERSION = 4;

    private static AppDatabase instance;

    public abstract VisionItemDao visionItemDao();

    public abstract EventDao eventDao();

    public abstract StickyNoteDao stickyNoteDao();

    public abstract DeletedItemDao deletedItemDao();

    public abstract UserDao userDao();

    // Migration 1 -> 2: adds the `users` table and `events.updatedAt` column.
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `users` (" +
                            "`id` TEXT NOT NULL, `name` TEXT NOT NULL, `email` TEXT NOT NULL, " +
                            "`avatarUrl` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, `bio` TEXT NOT NULL, PRIMARY KEY(`id`))");
            database.execSQL(
                    "ALTER TABLE `events` ADD COLUMN `updatedAt` INTEGER NOT NULL DEFAULT 0");
        }
    };

    // Migration 2 -> 3: notes can be archived.
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE `sticky_notes` ADD COLUMN `archived` INTEGER NOT NULL DEFAULT 0");
        }
    };

    // Migration 3 -> 4: ids shared between phones, remembered deletions, and vision categories.
    // The Bible verses moved out of the database; they are read from the app's own file.
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            for (String table : new String[] { "vision_items", "events", "sticky_notes" }) {
                database.execSQL("ALTER TABLE `" + table + "` ADD COLUMN `syncId` TEXT NOT NULL DEFAULT ''");
                // Earlier versions named the cloud copy after the local id, so keep matching it.
                database.execSQL("UPDATE `" + table + "` SET `syncId` = CAST(`id` AS TEXT)");
            }
            database.execSQL("ALTER TABLE `vision_items` ADD COLUMN `category` TEXT");
            database.execSQL("ALTER TABLE `vision_items` ADD COLUMN `achieved` INTEGER NOT NULL DEFAULT 0");
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `deleted_items` (" +
                            "`collection` TEXT NOT NULL, `syncId` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, `deletedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`collection`, `syncId`))");
            database.execSQL("DROP TABLE IF EXISTS `bible_verses`");
        }
    };

    // Add one entry for every version bump. There is deliberately no destructive
    // fallback: a missing migration must fail loudly, never erase the user's data.
    static final Migration[] MIGRATIONS = { MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4 };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "visionboard_database")
                    .addMigrations(MIGRATIONS)
                    .build();
        }
        return instance;
    }
}
