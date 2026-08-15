package com.visionboard.app.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.visionboard.app.models.BibleVerse;
import com.visionboard.app.models.Event;
import com.visionboard.app.models.StickyNote;
import com.visionboard.app.models.VisionItem;
import com.visionboard.app.models.User;

@Database(entities = { VisionItem.class, Event.class, StickyNote.class, BibleVerse.class,
        User.class }, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract VisionItemDao visionItemDao();

    public abstract EventDao eventDao();

    public abstract StickyNoteDao stickyNoteDao();

    public abstract BibleVerseDao bibleVerseDao();

    public abstract UserDao userDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "visionboard_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
