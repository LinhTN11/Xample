package com.example.xample.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.AddEditTaskActivity;
import com.example.xample.R;
import com.example.xample.adapter.FolderExpandableAdapter;
import com.example.xample.adapter.TaskAdapter;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Folder;
import com.example.xample.database.Task;
import com.example.xample.dialogs.TaskPreviewDialog;
import com.example.xample.model.FolderWithTasks;
import com.example.xample.utils.SessionManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class TasksFragment extends Fragment implements
        TaskAdapter.OnTaskClickListener {

    private RecyclerView recyclerView;
    private TaskAdapter taskAdapter;
    private FloatingActionButton fabAddTask;

    // New variables for folder expandable view
    private RecyclerView rvFoldersWithTasks;
    private FolderExpandableAdapter folderExpandableAdapter;
    private SearchView searchView;
    private ChipGroup chipGroupFilters;
    private View emptyStateLayout;

    private AppDatabase database;
    private SessionManager sessionManager;
    private int currentUserId;
    private String filterType = "ACTIVE";

    public static int targetFolderId = -1;
    public static int targetTaskId = -1;

    public static TasksFragment newInstance(String filter) {
        return newInstance(filter, -1, -1);
    }

    public static TasksFragment newInstance(String filter, int folderId, int taskId) {
        TasksFragment fragment = new TasksFragment();
        Bundle args = new Bundle();
        args.putString("FILTER", filter);
        args.putInt("FOLDER_ID", folderId);
        args.putInt("TASK_ID", taskId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        try {
            View view = inflater.inflate(R.layout.fragment_tasks, container, false);

            // Initialize core components first
            sessionManager = new SessionManager(requireContext());
            database = AppDatabase.getInstance(requireContext());
            currentUserId = sessionManager.getUserId();

            if (getArguments() != null) {
                filterType = getArguments().getString("FILTER", "ACTIVE");
                targetFolderId = getArguments().getInt("FOLDER_ID", -1);
                targetTaskId = getArguments().getInt("TASK_ID", -1);
                TasksFragment.targetFolderId = targetFolderId;
                TasksFragment.targetTaskId = targetTaskId;
            }

            // Initialize views
            initViews(view);

            // Setup components only after views are initialized
            setupRecyclerView();
            setupFilters();

            // Create sample data if needed (for testing)
            createSampleDataIfNeeded();

            // Load data last
            loadTasks();

            return view;
        } catch (Exception e) {
            e.printStackTrace();
            // Return a simple view if there's an error
            TextView errorView = new TextView(requireContext());
            errorView.setText("Error loading tasks");
            errorView.setGravity(android.view.Gravity.CENTER);
            return errorView;
        }
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewTasks);
        searchView = view.findViewById(R.id.searchView);
        chipGroupFilters = view.findViewById(R.id.chipGroupFilters);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);
        // Initialize folder expandable RecyclerView
        rvFoldersWithTasks = view.findViewById(R.id.rvFoldersWithTasks);
        fabAddTask = view.findViewById(R.id.fabAddTask);

        if (fabAddTask != null) {
            fabAddTask.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
                startActivity(intent);
            });
        }

        // Setup folder expandable RecyclerView
            if (rvFoldersWithTasks != null) {
                folderExpandableAdapter = new FolderExpandableAdapter(requireContext(), new ArrayList<>(), this, getChildFragmentManager());
                rvFoldersWithTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
                rvFoldersWithTasks.setAdapter(folderExpandableAdapter);
                rvFoldersWithTasks.setNestedScrollingEnabled(false);
            }
    }

    private void setupRecyclerView() {
        try {
            // Setup tasks recycler view only - use constructor with FragmentManager for preview dialog
            if (recyclerView != null) {
                taskAdapter = new TaskAdapter(requireContext(), new ArrayList<>(), this, getChildFragmentManager());
                recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
                recyclerView.setAdapter(taskAdapter);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupFilters() {
        // Setup search
        if (searchView != null) {
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    searchTasks(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    if (newText.isEmpty()) {
                        loadTasks(); // Return to folder view
                    } else {
                        searchTasks(newText);
                    }
                    return true;
                }
            });
        }

        // Setup filter chips
        if (chipGroupFilters != null) {
            chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (!checkedIds.isEmpty()) {
                    int checkedId = checkedIds.get(0);
                    Chip chip = group.findViewById(checkedId);
                    if (chip != null) {
                        filterType = chip.getTag().toString();
                        loadTasks();
                    }
                }
            });
        }

        // Show folder expandable view instead of simple tasks view
        showFoldersView();
        loadFoldersWithTasks();
    }
    private void loadFoldersWithTasks() {
        try {
            // Get all folders and tasks without folder in parallel
            database.folderDao().getAllFoldersByUser(currentUserId).observe(getViewLifecycleOwner(), folders -> {
                database.taskDao().getTasksWithoutFolder(currentUserId).observe(getViewLifecycleOwner(), tasksWithoutFolder -> {
                    List<FolderWithTasks> folderWithTasksList = new ArrayList<>();

                    // Add tasks without folder first (if any)
                    if (tasksWithoutFolder != null && !tasksWithoutFolder.isEmpty()) {
                        List<Task> filteredTasksWithoutFolder = filterTasksByType(tasksWithoutFolder);
                        if (!filteredTasksWithoutFolder.isEmpty()) {
                            folderWithTasksList.add(new FolderWithTasks(filteredTasksWithoutFolder));
                        }
                    }

                    // If there are folders, get tasks for each folder synchronously in background
                    if (folders != null && !folders.isEmpty()) {
                        new Thread(() -> {
                            List<FolderWithTasks> tempList = new ArrayList<>(folderWithTasksList);

                            for (Folder folder : folders) {
                                List<Task> tasks = database.taskDao().getTasksByFolderSync(currentUserId, folder.getId());
                                List<Task> filteredTasks = filterTasksByType(tasks);
                                if (!filteredTasks.isEmpty()) {
                                    tempList.add(new FolderWithTasks(folder, filteredTasks));
                                }
                            }

                            // Update UI on main thread
                            requireActivity().runOnUiThread(() -> {
                                if (folderExpandableAdapter != null) {
                                    folderExpandableAdapter.setFolderWithTasks(tempList);
                                }
                                updateEmptyState(tempList);
                            });
                        }).start();
                    } else {
                        // No folders, just update with tasks without folder
                        if (folderExpandableAdapter != null) {
                            folderExpandableAdapter.setFolderWithTasks(folderWithTasksList);
                        }
                        updateEmptyState(folderWithTasksList);
                    }
                });
            });
        } catch (Exception e) {
            e.printStackTrace();
            showTasksView();
        }
    }

    private List<Task> filterTasksByType(List<Task> tasks) {
        if (tasks == null) return new ArrayList<>();

        List<Task> filteredTasks = new ArrayList<>();
        for (Task task : tasks) {
            switch (filterType) {
                case "ALL":
                    filteredTasks.add(task);
                    break;
                case "COMPLETED":
                    if (task.isCompleted()) {
                        filteredTasks.add(task);
                    }
                    break;
                case "FAVORITES":
                    if (task.isFavorite()) {
                        filteredTasks.add(task);
                    }
                    break;
                case "ACTIVE":
                default:
                    if (!task.isCompleted()) {
                        filteredTasks.add(task);
                    }
                    break;
            }
        }
        return filteredTasks;
    }

    private void showFoldersView() {
        try {
            // Hide normal tasks view and show folder expandable view
            if (recyclerView != null) {
                recyclerView.setVisibility(View.GONE);
            }
            if (rvFoldersWithTasks != null) {
                rvFoldersWithTasks.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void updateEmptyState(List<FolderWithTasks> folderWithTasksList) {
        boolean isEmpty = folderWithTasksList.isEmpty();

        if (emptyStateLayout != null) {
            emptyStateLayout.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }

        if (rvFoldersWithTasks != null) {
            rvFoldersWithTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

    private void searchTasks(String query) {
        if (database == null || query.isEmpty()) {
            return;
        }

        String searchQuery = "%" + query + "%";

        try {
            // First: Try to search by folder name
            new Thread(() -> {
                try {
                    List<Folder> matchingFolders = database.folderDao().searchFoldersByName(currentUserId, searchQuery);

                    if (matchingFolders != null && !matchingFolders.isEmpty()) {
                        // Found matching folders - display tasks in these folders
                        requireActivity().runOnUiThread(() -> {
                            showTasksInFolders(matchingFolders);
                        });
                        return;
                    }

                    // No matching folders - search by other criteria
                    requireActivity().runOnUiThread(() -> {
                        searchTasksByQuery(query, searchQuery);
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    requireActivity().runOnUiThread(() -> {
                        searchTasksByQuery(query, searchQuery);
                    });
                }
            }).start();
        } catch (Exception e) {
            e.printStackTrace();
            searchTasksByQuery(query, searchQuery);
        }
    }

    private void searchTasksByQuery(String query, String searchQuery) {
        try {
            // Check nếu query là số (partial date search: "1", "15", "15/", "15/1", etc.)
            if (query.matches("\\d+[/-]?\\d*")) {
                // Có thể là partial date input
                searchTasksByPartialDate(query);
            }
            // Check nếu query có chứa ngày đầy đủ (format: dd/MM hoặc dd-MM)
            else if (query.matches(".*\\d{1,2}[/-]\\d{1,2}.*")) {
                searchTasksByDate(query, searchQuery);
            }
            // Check nếu query là priority (Cao, Trung bình, Thấp)
            else if (query.toLowerCase().contains("cao") ||
                     query.toLowerCase().contains("trung bình") ||
                     query.toLowerCase().contains("thấp")) {
                searchTasksByPriority(query, searchQuery);
            }
            // Default: Search theo title, description, tags, priority
            else {
                searchTasksAdvanced(searchQuery);
            }
        } catch (Exception e) {
            e.printStackTrace();
            searchTasksAdvanced(searchQuery);
        }
    }

    private void showTasksInFolders(List<Folder> folders) {
        try {
            showTasksView();

            // Get all tasks in these folders
            new Thread(() -> {
                try {
                    List<Task> allTasks = new ArrayList<>();

                    for (Folder folder : folders) {
                        List<Task> tasksInFolder = database.taskDao().getTasksByFolderSync(currentUserId, folder.getId());
                        if (tasksInFolder != null) {
                            allTasks.addAll(tasksInFolder);
                        }
                    }

                    List<Task> filteredTasks = filterTasksByType(allTasks);

                    requireActivity().runOnUiThread(() -> {
                        if (taskAdapter != null) {
                            taskAdapter.setTasks(filteredTasks);
                        }

                        if (emptyStateLayout != null) {
                            emptyStateLayout.setVisibility(filteredTasks.isEmpty() ? View.VISIBLE : View.GONE);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchTasksByPartialDate(String query) {
        try {
            // Parse partial date input
            String[] parts = query.split("[/-]");
            int day = -1;
            int month = -1;
            int year = -1;
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);

            if (parts.length == 1) {
                // Only one number entered: "2", "15", "2025", etc.
                String numStr = parts[0].trim();

                try {
                    int num = Integer.parseInt(numStr);

                    // Determine what this number is
                    if (numStr.length() == 1) {
                        // Single digit: "2", "3", etc. → day prefix (2, 20-29)
                        searchTasksByDayPrefix(numStr);
                    } else if (numStr.length() == 2) {
                        // Two digits: "15", "29" → exact day (1-31) or month (1-12)?
                        if (num >= 1 && num <= 31) {
                            searchTasksByDay(num);
                        } else {
                            searchTasksAdvanced("%" + query + "%");
                        }
                    } else if (numStr.length() == 4) {
                        // Four digits: "2025" → year
                        year = num;
                        searchTasksByYear(year);
                    } else {
                        // Other length → try as day if valid
                        if (num >= 1 && num <= 31) {
                            searchTasksByDay(num);
                        } else {
                            searchTasksAdvanced("%" + query + "%");
                        }
                    }
                } catch (NumberFormatException e) {
                    searchTasksAdvanced("%" + query + "%");
                }
                return;
            } else if (parts.length == 2) {
                // Two numbers entered: "15/11", "11/2025", etc.
                try {
                    int first = Integer.parseInt(parts[0].trim());
                    int second = Integer.parseInt(parts[1].trim());

                    if (parts[1].trim().length() == 4) {
                        // Format: "15/2025" → day/year
                        day = first;
                        year = second;
                        if (day >= 1 && day <= 31) {
                            searchTasksByDayYear(day, year);
                        } else {
                            searchTasksAdvanced("%" + query + "%");
                        }
                    } else if (parts[1].trim().length() == 2) {
                        // Format: "15/11" → day/month
                        day = first;
                        month = second;
                        if (day >= 1 && day <= 31 && month >= 1 && month <= 12) {
                            searchTasksByDateFull(day, month, currentYear);
                        } else {
                            searchTasksAdvanced("%" + query + "%");
                        }
                    } else {
                        searchTasksAdvanced("%" + query + "%");
                    }
                } catch (NumberFormatException e) {
                    searchTasksAdvanced("%" + query + "%");
                }
                return;
            } else if (parts.length >= 3) {
                // Three numbers entered: "15/11/2025"
                try {
                    day = Integer.parseInt(parts[0].trim());
                    month = Integer.parseInt(parts[1].trim());
                    year = Integer.parseInt(parts[2].trim());

                    if (day >= 1 && day <= 31 && month >= 1 && month <= 12) {
                        searchTasksByDateFull(day, month, year);
                    } else {
                        searchTasksAdvanced("%" + query + "%");
                    }
                } catch (NumberFormatException e) {
                    searchTasksAdvanced("%" + query + "%");
                }
                return;
            }

            // Fallback
            searchTasksAdvanced("%" + query + "%");
        } catch (Exception e) {
            e.printStackTrace();
            searchTasksAdvanced("%" + query + "%");
        }
    }

    private void searchTasksByYear(int year) {
        try {
            if (database == null || year < 2000 || year > 2100) {
                return;
            }

            java.util.Calendar calendar = java.util.Calendar.getInstance();

            // Start of year: 1/1/year 00:00:00
            calendar.set(year, 0, 1, 0, 0, 0);
            long startDate = calendar.getTimeInMillis();

            // End of year: 31/12/year 23:59:59
            calendar.set(year, 11, 31, 23, 59, 59);
            long endDate = calendar.getTimeInMillis();

            if (database != null) {
                database.taskDao().searchTasksByDateOnly(currentUserId, startDate, endDate)
                        .observe(getViewLifecycleOwner(), tasks -> {
                            if (tasks != null) {
                                showTasksView();
                                if (taskAdapter != null) {
                                    taskAdapter.setTasks(filterTasksByType(tasks));
                                }
                                if (emptyStateLayout != null) {
                                    emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                                }
                            }
                        });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchTasksByDayYear(int day, int year) {
        try {
            if (database == null || day < 1 || day > 31 || year < 2000 || year > 2100) {
                return;
            }

            // Search for all months with this day in this year
            if (database != null) {
                database.taskDao().searchTasksByDayYear(currentUserId, day, year)
                        .observe(getViewLifecycleOwner(), tasks -> {
                            if (tasks != null) {
                                showTasksView();
                                if (taskAdapter != null) {
                                    taskAdapter.setTasks(filterTasksByType(tasks));
                                }
                                if (emptyStateLayout != null) {
                                    emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                                }
                            }
                        });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchTasksByDayPrefix(String prefix) {
        try {
            if (database == null || prefix.length() != 1) {
                return;
            }

            if (database != null) {
                // Search for all tasks with day starting with this digit
                database.taskDao().searchTasksByDayPrefix(currentUserId, prefix + "%")
                        .observe(getViewLifecycleOwner(), tasks -> {
                            if (tasks != null) {
                                showTasksView();
                                if (taskAdapter != null) {
                                    taskAdapter.setTasks(filterTasksByType(tasks));
                                }
                                if (emptyStateLayout != null) {
                                    emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                                }
                            }
                        });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchTasksByDay(int day) {
        try {
            if (database == null || day < 1 || day > 31) {
                return;
            }

            if (database != null) {
                // Search for all tasks with this day (any month, any year)
                database.taskDao().searchTasksByDay(currentUserId, day)
                        .observe(getViewLifecycleOwner(), tasks -> {
                            if (tasks != null) {
                                showTasksView();
                                if (taskAdapter != null) {
                                    taskAdapter.setTasks(filterTasksByType(tasks));
                                }
                                if (emptyStateLayout != null) {
                                    emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                                }
                            }
                        });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchTasksByDateFull(int day, int month, int year) {
        try {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.set(year, month - 1, day, 0, 0, 0);
            long startDate = calendar.getTimeInMillis();

            calendar.set(year, month - 1, day, 23, 59, 59);
            long endDate = calendar.getTimeInMillis();

            if (database != null) {
                database.taskDao().searchTasksByDateOnly(currentUserId, startDate, endDate)
                        .observe(getViewLifecycleOwner(), tasks -> {
                            if (tasks != null) {
                                showTasksView();
                                if (taskAdapter != null) {
                                    taskAdapter.setTasks(filterTasksByType(tasks));
                                }
                                if (emptyStateLayout != null) {
                                    emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                                }
                            }
                        });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchTasksAdvanced(String searchQuery) {
        try {
            if (database == null) {
                return;
            }

            database.taskDao().searchTasksAdvanced(currentUserId, searchQuery)
                    .observe(getViewLifecycleOwner(), tasks -> {
                        if (tasks != null) {
                            // Switch to simple task view for search results
                            showTasksView();
                            if (taskAdapter != null) {
                                taskAdapter.setTasks(filterTasksByType(tasks));
                            }

                            // Update empty state
                            if (emptyStateLayout != null) {
                                emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                            }
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchTasksByDate(String query, String searchQuery) {
        try {
            // Parse date từ query
            String[] dateParts = query.split("[/-]");
            if (dateParts.length < 2) {
                searchTasksAdvanced(searchQuery);
                return;
            }

            int day = Integer.parseInt(dateParts[0].trim());
            int month = Integer.parseInt(dateParts[1].trim());

            // Validate date
            if (day < 1 || day > 31 || month < 1 || month > 12) {
                searchTasksAdvanced(searchQuery);
                return;
            }

            // Create date range cho ngày đó
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.set(java.util.Calendar.DAY_OF_MONTH, day);
            calendar.set(java.util.Calendar.MONTH, month - 1);
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
            calendar.set(java.util.Calendar.MINUTE, 0);
            calendar.set(java.util.Calendar.SECOND, 0);
            long startDate = calendar.getTimeInMillis();

            calendar.set(java.util.Calendar.HOUR_OF_DAY, 23);
            calendar.set(java.util.Calendar.MINUTE, 59);
            calendar.set(java.util.Calendar.SECOND, 59);
            long endDate = calendar.getTimeInMillis();

            if (database != null) {
                // Use date-only search without text filter
                database.taskDao().searchTasksByDateOnly(currentUserId, startDate, endDate)
                        .observe(getViewLifecycleOwner(), tasks -> {
                            if (tasks != null) {
                                showTasksView();
                                if (taskAdapter != null) {
                                    taskAdapter.setTasks(filterTasksByType(tasks));
                                }
                                if (emptyStateLayout != null) {
                                    emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                                }
                            }
                        });
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
            searchTasksAdvanced(searchQuery);
        } catch (Exception e) {
            e.printStackTrace();
            searchTasksAdvanced(searchQuery);
        }
    }

    private void searchTasksByPriority(String query, String searchQuery) {
        try {
            String priority = "MEDIUM"; // Default

            if (query.toLowerCase().contains("cao")) {
                priority = "HIGH";
            } else if (query.toLowerCase().contains("thấp")) {
                priority = "LOW";
            }

            if (database != null) {
                database.taskDao().searchTasksByPriority(currentUserId, priority, searchQuery)
                        .observe(getViewLifecycleOwner(), tasks -> {
                            if (tasks != null) {
                                showTasksView();
                                if (taskAdapter != null) {
                                    taskAdapter.setTasks(filterTasksByType(tasks));
                                }
                                if (emptyStateLayout != null) {
                                    emptyStateLayout.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                                }
                            }
                        });
            }
        } catch (Exception e) {
            e.printStackTrace();
            searchTasksAdvanced(searchQuery);
        }
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
        intent.putExtra("TASK_ID", task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskPreview(Task task) {
        try {
            // Simplified - just navigate to edit instead of showing preview dialog
            Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
            intent.putExtra("TASK_ID", task.getId());
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showTasksView() {
        try {
            if (recyclerView != null) {
                recyclerView.setVisibility(View.VISIBLE);
            }
            if (rvFoldersWithTasks != null) {
                rvFoldersWithTasks.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void onTaskComplete(Task task) {
        new Thread(() -> {
            task.setCompleted(!task.isCompleted());
            task.setUpdatedAt(System.currentTimeMillis());
            database.taskDao().update(task);
        }).start();
    }

    @Override
    public void onTaskDelete(Task task) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa công việc")
                .setMessage("Bạn có chắc muốn xóa công việc này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    new Thread(() -> {
                        // Delete the task
                        database.taskDao().delete(task);

                        // Update folder task count if task belongs to a folder
                        if (task.getFolderId() > 0) {
                            database.folderDao().updateTaskCount(task.getFolderId());
                        }
                    }).start();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }



    private void loadTasks() {
        try {
            // Show folder expandable view instead of simple tasks view
            showFoldersView();
            loadFoldersWithTasks();
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback - just show tasks view without data
            showTasksView();
        }
    }

    private void createSampleDataIfNeeded() {
        new Thread(() -> {
            try {
                // Check if we already have folders
                List<Folder> existingFolders = database.folderDao().getAllFoldersByUserSync(currentUserId);
                if (existingFolders.isEmpty()) {
                    // Create sample folders
                    Folder workFolder = new Folder(currentUserId, "Công việc", "#4CAF50", "💼");
                    long workFolderId = database.folderDao().insert(workFolder);

                    Folder personalFolder = new Folder(currentUserId, "Cá nhân", "#2196F3", "🏠");
                    long personalFolderId = database.folderDao().insert(personalFolder);

                    Folder studyFolder = new Folder(currentUserId, "Học tập", "#FF9800", "📚");
                    long studyFolderId = database.folderDao().insert(studyFolder);

                    // Create sample tasks
                    Task task1 = new Task(currentUserId, "Hoàn thành báo cáo", "Viết báo cáo tháng cho team", "HIGH");
                    task1.setFolderId((int) workFolderId);
                    database.taskDao().insert(task1);

                    Task task2 = new Task(currentUserId, "Meeting với khách hàng", "Họp với khách hàng lúc 2PM", "MEDIUM");
                    task2.setFolderId((int) workFolderId);
                    database.taskDao().insert(task2);

                    Task task3 = new Task(currentUserId, "Mua sắm", "Mua thực phẩm cho tuần", "LOW");
                    task3.setFolderId((int) personalFolderId);
                    database.taskDao().insert(task3);

                    Task task4 = new Task(currentUserId, "Đọc sách", "Đọc chương 5-7", "MEDIUM");
                    task4.setFolderId((int) studyFolderId);
                    database.taskDao().insert(task4);

                    // Task without folder
                    Task task5 = new Task(currentUserId, "Gọi điện cho mẹ", "Gọi điện hỏi thăm sức khỏe", "HIGH");
                    task5.setFolderId(0); // No folder
                    database.taskDao().insert(task5);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasks();
    }
}
