package com.example.xample.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class, Task.class, Category.class, Folder.class, Tag.class, TaskTag.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract TaskDao taskDao();
    public abstract CategoryDao categoryDao();
    public abstract FolderDao folderDao();
    public abstract TagDao tagDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "task_master_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}

