package com.example.xample.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    long insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Task>> getAllTasksByUser(int userId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 0 ORDER BY CASE priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 END, createdAt DESC")
    LiveData<List<Task>> getActiveTasksByUser(int userId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1 ORDER BY updatedAt DESC")
    LiveData<List<Task>> getCompletedTasksByUser(int userId);

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    Task getTaskById(int taskId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isFavorite = 1 ORDER BY createdAt DESC")
    LiveData<List<Task>> getFavoriteTasksByUser(int userId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND categoryId = :categoryId ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksByCategory(int userId, int categoryId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND folderId = :folderId ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksByFolder(int userId, int folderId);

    @Query("SELECT * FROM tasks WHERE folderId = :folderId ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksByFolder(int folderId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND folderId = :folderId ORDER BY createdAt DESC")
    List<Task> getTasksByFolderSync(int userId, int folderId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND (title LIKE :query OR description LIKE :query) ORDER BY createdAt DESC")
    LiveData<List<Task>> searchTasks(int userId, String query);

    // Advanced search - search by title, description, tags, folder, priority
    @Query("SELECT * FROM tasks WHERE userId = :userId AND " +
            "(title LIKE :query OR description LIKE :query OR tags LIKE :query OR priority LIKE :query) " +
            "ORDER BY createdAt DESC")
    LiveData<List<Task>> searchTasksAdvanced(int userId, String query);

    // Search by folder
    @Query("SELECT * FROM tasks WHERE userId = :userId AND folderId = :folderId AND " +
            "(title LIKE :query OR description LIKE :query OR tags LIKE :query) " +
            "ORDER BY createdAt DESC")
    LiveData<List<Task>> searchTasksByFolder(int userId, int folderId, String query);

    // Search by date range
    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDate >= :startDate AND dueDate <= :endDate AND " +
            "(title LIKE :query OR description LIKE :query) " +
            "ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasksByDateRange(int userId, long startDate, long endDate, String query);

    // Search by date range only (no text filter)
    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDate >= :startDate AND dueDate <= :endDate " +
            "ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasksByDateOnly(int userId, long startDate, long endDate);

    // Search by day of month (any month/year) - for partial date search like "15"
    @Query("SELECT * FROM tasks WHERE userId = :userId AND " +
            "CAST(strftime('%d', dueDate / 1000, 'unixepoch') AS INTEGER) = :day " +
            "ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasksByDay(int userId, int day);

    // Search by day prefix - for partial input like "2" to find 2, 20-29
    @Query("SELECT * FROM tasks WHERE userId = :userId AND " +
            "strftime('%d', dueDate / 1000, 'unixepoch') LIKE :dayPrefix " +
            "ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasksByDayPrefix(int userId, String dayPrefix);

    // Search by year - find all tasks in a specific year
    @Query("SELECT * FROM tasks WHERE userId = :userId AND " +
            "CAST(strftime('%Y', dueDate / 1000, 'unixepoch') AS INTEGER) = :year " +
            "ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasksByYear(int userId, int year);

    // Search by day and year - find all tasks on a specific day in a specific year (any month)
    @Query("SELECT * FROM tasks WHERE userId = :userId AND " +
            "CAST(strftime('%d', dueDate / 1000, 'unixepoch') AS INTEGER) = :day AND " +
            "CAST(strftime('%Y', dueDate / 1000, 'unixepoch') AS INTEGER) = :year " +
            "ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasksByDayYear(int userId, int day, int year);

    // Search by priority
    @Query("SELECT * FROM tasks WHERE userId = :userId AND priority = :priority AND " +
            "(title LIKE :query OR description LIKE :query) " +
            "ORDER BY createdAt DESC")
    LiveData<List<Task>> searchTasksByPriority(int userId, String priority, String query);


    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND isCompleted = 0")
    LiveData<Integer> getActiveTaskCount(int userId);

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND isCompleted = 1")
    LiveData<Integer> getCompletedTaskCount(int userId);

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND dueDate > 0 AND dueDate < :endTime AND isCompleted = 0")
    LiveData<Integer> getUpcomingTaskCount(int userId, long endTime);

    @Query("DELETE FROM tasks WHERE userId = :userId")
    void deleteAllTasksByUser(int userId);

    // Query để lấy tasks không thuộc folder nào (folderId = 0)
    @Query("SELECT * FROM tasks WHERE userId = :userId AND folderId = 0 ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksWithoutFolder(int userId);
}

