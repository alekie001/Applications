package com.visionboard.app.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.visionboard.app.models.BibleVerse;
import com.visionboard.app.models.Event;
import com.visionboard.app.models.StickyNote;
import com.visionboard.app.models.User;
import com.visionboard.app.models.VisionItem;

@Database(entities = { VisionItem.class, Event.class, StickyNote.class, BibleVerse.class,
        User.class }, version = AppDatabase.VERSION)
public abstract class AppDatabase extends RoomDatabase {

    static final int VERSION = 3;

    private static AppDatabase instance;

    public abstract VisionItemDao visionItemDao();

    public abstract EventDao eventDao();

    public abstract StickyNoteDao stickyNoteDao();

    public abstract BibleVerseDao bibleVerseDao();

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

    // Add one entry for every version bump. There is deliberately no destructive
    // fallback: a missing migration must fail loudly, never erase the user's data.
    static final Migration[] MIGRATIONS = { MIGRATION_1_2, MIGRATION_2_3 };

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
