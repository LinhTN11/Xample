package com.example.xample.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TagDao {

    @Insert
    long insert(Tag tag);

    @Update
    void update(Tag tag);

    @Delete
    void delete(Tag tag);

    @Query("SELECT * FROM tags WHERE userId = :userId ORDER BY name ASC")
    LiveData<List<Tag>> getAllTagsByUser(int userId);

    @Query("SELECT * FROM tags WHERE userId = :userId ORDER BY name ASC")
    LiveData<List<Tag>> getTagsByUser(int userId);

    @Query("SELECT * FROM tags WHERE userId = :userId ORDER BY name ASC")
    List<Tag> getAllTagsByUserSync(int userId);

    @Query("SELECT * FROM tags WHERE id = :tagId LIMIT 1")
    Tag getTagById(int tagId);

    @Query("SELECT * FROM tags WHERE userId = :userId AND name = :name LIMIT 1")
    Tag getTagByName(int userId, String name);

    // Get tags for a specific task
    @Query("SELECT tags.* FROM tags " +
            "INNER JOIN task_tags ON tags.id = task_tags.tagId " +
            "WHERE task_tags.taskId = :taskId " +
            "ORDER BY tags.name ASC")
    LiveData<List<Tag>> getTagsForTask(int taskId);

    @Query("SELECT tags.* FROM tags " +
            "INNER JOIN task_tags ON tags.id = task_tags.tagId " +
            "WHERE task_tags.taskId = :taskId " +
            "ORDER BY tags.name ASC")
    List<Tag> getTagsForTaskSync(int taskId);

    // Get tasks for a specific tag
    @Query("SELECT tasks.* FROM tasks " +
            "INNER JOIN task_tags ON tasks.id = task_tags.taskId " +
            "WHERE task_tags.tagId = :tagId " +
            "ORDER BY tasks.createdAt DESC")
    LiveData<List<Task>> getTasksForTag(int tagId);

    @Query("UPDATE tags SET usageCount = (SELECT COUNT(*) FROM task_tags WHERE tagId = :tagId) WHERE id = :tagId")
    void updateUsageCount(int tagId);

    @Query("SELECT COUNT(*) FROM task_tags WHERE tagId = :tagId")
    int getTaskCountForTag(int tagId);

    @Query("DELETE FROM tags WHERE userId = :userId")
    void deleteAllTagsByUser(int userId);

    // Task-Tag junction operations
    @Insert
    void insertTaskTag(TaskTag taskTag);

    @Delete
    void deleteTaskTag(TaskTag taskTag);

    @Query("DELETE FROM task_tags WHERE taskId = :taskId")
    void deleteAllTagsForTask(int taskId);

    @Query("DELETE FROM task_tags WHERE taskId = :taskId AND tagId = :tagId")
    void deleteTaskTag(int taskId, int tagId);

    @Query("SELECT * FROM task_tags WHERE taskId = :taskId")
    List<TaskTag> getTaskTagsSync(int taskId);
}

