package com.example.xample.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "tags")
public class Tag implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private String name;
    private String color;
    private long createdAt;
    private int usageCount; // How many tasks use this tag

    public Tag(int userId, String name, String color) {
        this.userId = userId;
        this.name = name;
        this.color = color;
        this.createdAt = System.currentTimeMillis();
        this.usageCount = 0;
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

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }
}

