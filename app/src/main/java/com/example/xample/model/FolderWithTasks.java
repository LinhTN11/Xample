package com.example.xample.model;

import com.example.xample.database.Folder;
import com.example.xample.database.Task;

import java.util.List;

public class FolderWithTasks {
    private Folder folder;
    private List<Task> tasks;
    private boolean isExpanded;

    public FolderWithTasks(Folder folder, List<Task> tasks) {
        this.folder = folder;
        this.tasks = tasks;
        this.isExpanded = true; // Mặc định mở rộng
    }

    // Constructor cho tasks không thuộc folder nào (folder null)
    public FolderWithTasks(List<Task> tasks) {
        this.folder = null;
        this.tasks = tasks;
        this.isExpanded = true;
    }

    public Folder getFolder() {
        return folder;
    }

    public void setFolder(Folder folder) {
        this.folder = folder;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }

    public String getFolderName() {
        return folder != null ? folder.getName() : "Không có thư mục";
    }

    public String getFolderIcon() {
        return folder != null ? folder.getIcon() : "📝";
    }

    public String getFolderColor() {
        return folder != null ? folder.getColor() : "#6200EE";
    }

    public int getTaskCount() {
        return tasks != null ? tasks.size() : 0;
    }
}
