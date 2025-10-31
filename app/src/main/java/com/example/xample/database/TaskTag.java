package com.example.xample.database;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Junction table for many-to-many relationship between Tasks and Tags
 */
@Entity(tableName = "task_tags",
        primaryKeys = {"taskId", "tagId"},
        foreignKeys = {
                @ForeignKey(entity = Task.class,
                        parentColumns = "id",
                        childColumns = "taskId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Tag.class,
                        parentColumns = "id",
                        childColumns = "tagId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {@Index("taskId"), @Index("tagId")})
public class TaskTag {
    private int taskId;
    private int tagId;

    public TaskTag(int taskId, int tagId) {
        this.taskId = taskId;
        this.tagId = tagId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getTagId() {
        return tagId;
    }

    public void setTagId(int tagId) {
        this.tagId = tagId;
    }
}

