package com.example.xample.model;

public class Folder {
    private String name;
    private int taskCount;
    private int color;
    private long id;

    public Folder(long id, String name, int taskCount, int color) {
        this.id = id;
        this.name = name;
        this.taskCount = taskCount;
        this.color = color;
    }

    // Getters
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public int getColor() {
        return color;
    }

    // Setters
    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTaskCount(int taskCount) {
        this.taskCount = taskCount;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
