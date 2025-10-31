package com.example.xample.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "folders")
public class Folder implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private String name;
    private String color;
    private String icon;
    private long createdAt;
    private int taskCount; // Denormalized count for performance

    public Folder(int userId, String name, String color, String icon) {
        this.userId = userId;
        this.name = name;
        this.color = color;
        this.icon = icon;
        this.createdAt = System.currentTimeMillis();
        this.taskCount = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(int taskCount) {
        this.taskCount = taskCount;
    }
}

