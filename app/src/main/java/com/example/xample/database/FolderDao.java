package com.example.xample.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface FolderDao {

    @Insert
    long insert(Folder folder);

    @Update
    void update(Folder folder);

    @Delete
    void delete(Folder folder);

    @Query("SELECT * FROM folders WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Folder>> getAllFoldersByUser(int userId);

    @Query("SELECT * FROM folders WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Folder>> getFoldersByUser(int userId);

    @Query("SELECT * FROM folders WHERE userId = :userId ORDER BY createdAt DESC")
    List<Folder> getAllFoldersByUserSync(int userId);

    @Query("SELECT * FROM folders WHERE id = :folderId LIMIT 1")
    Folder getFolderById(int folderId);

    @Query("SELECT * FROM folders WHERE userId = :userId AND name = :name LIMIT 1")
    Folder getFolderByName(int userId, String name);

    // Search folders by name
    @Query("SELECT * FROM folders WHERE userId = :userId AND name LIKE :query ORDER BY name ASC")
    List<Folder> searchFoldersByName(int userId, String query);

    @Query("UPDATE folders SET taskCount = (SELECT COUNT(*) FROM tasks WHERE folderId = :folderId) WHERE id = :folderId")
    void updateTaskCount(int folderId);

    @Query("UPDATE folders SET taskCount = (SELECT COUNT(*) FROM tasks WHERE folderId = folders.id) WHERE userId = :userId")
    void refreshAllTaskCounts(int userId);

    @Query("DELETE FROM folders WHERE userId = :userId")
    void deleteAllFoldersByUser(int userId);

    // Query để lấy các folder với tasks
    @Query("SELECT f.*, " +
           "(SELECT COUNT(*) FROM tasks t WHERE t.folderId = f.id AND t.isCompleted = 0) as activeTaskCount " +
           "FROM folders f WHERE f.userId = :userId ORDER BY f.createdAt DESC")
    LiveData<List<Folder>> getFoldersWithTaskCounts(int userId);
}

