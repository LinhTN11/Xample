package com.example.xample;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.adapter.TagSelectionAdapter;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Folder;
import com.example.xample.database.Tag;
import com.example.xample.database.TaskTag;
import com.example.xample.database.Task;
import com.example.xample.utils.SessionManager;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditTaskActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etTags;
    private AutoCompleteTextView spinnerPriority, spinnerFolder;
    private Button btnSave, btnCancel;
    private ImageButton btnBack;
    private TextView tvSelectedDate, tvActivityTitle;
    private MaterialSwitch cbFavorite;
    private RecyclerView rvTags;
    private TagSelectionAdapter tagAdapter;

    private AppDatabase database;
    private SessionManager sessionManager;
    private ExecutorService executorService;

    private int selectedFolderId = 0;
    private Set<Integer> selectedTagIds = new HashSet<>();
    private List<Folder> folders = new ArrayList<>();
    private List<Tag> tags = new ArrayList<>();
    private int taskId = -1;
    private Task currentTask;
    private long selectedDueDate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_edit_task);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);
        executorService = Executors.newSingleThreadExecutor();

        initViews();
        setupPrioritySpinner();
        setupTagsRecyclerView();
        loadFolders();
        loadTags();

        // Check if editing existing task
        if (getIntent().hasExtra("TASK_ID")) {
            taskId = getIntent().getIntExtra("TASK_ID", -1);
            tvActivityTitle.setText("Chỉnh sửa");
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Sửa công việc");
            }
            loadTask();
        } else {
            tvActivityTitle.setText(getString(R.string.new_task));
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Thêm công việc");
            }
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvSelectedDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveTask());
        btnCancel.setOnClickListener(v -> finish());
        btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etTags = findViewById(R.id.etTags);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerFolder = findViewById(R.id.spinnerFolder);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnBack = findViewById(R.id.btnBack);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvActivityTitle = findViewById(R.id.tvActivityTitle);
        cbFavorite = findViewById(R.id.cbFavorite);
        rvTags = findViewById(R.id.rvTags);

        // Hide the old tags EditText (keeping for backward compatibility)
        if (etTags != null) {
            etTags.setVisibility(View.GONE);
        }
    }

    private void setupPrioritySpinner() {
        String[] priorities = {"Cao", "Trung bình", "Thấp"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, priorities);
        spinnerPriority.setAdapter(adapter);
        spinnerPriority.setText("Trung bình", false);
    }

    private void setupTagsRecyclerView() {
        tagAdapter = new TagSelectionAdapter(this, selectedTagIds -> {
            this.selectedTagIds = selectedTagIds;
        });
        rvTags.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvTags.setAdapter(tagAdapter);
    }

    private void loadFolders() {
        executorService.execute(() -> {
            folders = database.folderDao().getAllFoldersByUserSync(sessionManager.getUserId());
            runOnUiThread(() -> {
                List<String> folderNames = new ArrayList<>();
                folderNames.add("Không có thư mục");
                for (Folder folder : folders) {
                    folderNames.add(folder.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_dropdown_item_1line, folderNames);
                spinnerFolder.setAdapter(adapter);
                spinnerFolder.setText("Không có thư mục", false);

                // Setup folder creation from spinner
                spinnerFolder.setOnItemClickListener((parent, view, position, id) -> {
                    if (position == 0) {
                        selectedFolderId = 0;
                    } else {
                        selectedFolderId = folders.get(position - 1).getId();
                    }
                });
            });
        });
    }

    private void loadTags() {
        executorService.execute(() -> {
            tags = database.tagDao().getAllTagsByUserSync(sessionManager.getUserId());
            runOnUiThread(() -> {
                tagAdapter.setTags(tags);
            });
        });
    }

    /*
    // Removed: Add Tag Dialog - only selection allowed now
    private void showAddTagDialog() {
        AddTagDialog dialog = new AddTagDialog();
        dialog.setOnTagAddedListener(tag -> {
            tags.add(tag);
            tagAdapter.setTags(tags);
            selectedTagIds.add(tag.getId());
            tagAdapter.setSelectedTagIds(selectedTagIds);
        });
        dialog.show(getSupportFragmentManager(), "AddTagDialog");
    }

    // Removed: Add Folder Dialog - only selection allowed now
    private void showAddFolderDialog() {
        AddFolderDialog dialog = new AddFolderDialog();
        dialog.setOnFolderAddedListener(folder -> {
            // Reload folders to update the spinner
            executorService.execute(() -> {
                folders = database.folderDao().getAllFoldersByUserSync(sessionManager.getUserId());
                runOnUiThread(() -> {
                    List<String> folderNames = new ArrayList<>();
                    folderNames.add("Không có thư mục");
                    for (Folder f : folders) {
                        folderNames.add(f.getName());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                            android.R.layout.simple_dropdown_item_1line, folderNames);
                    spinnerFolder.setAdapter(adapter);

                    // Auto-select the newly added folder
                    selectedFolderId = folder.getId();
                    spinnerFolder.setText(folder.getName(), false);
                });
            });
        });
        dialog.show(getSupportFragmentManager(), "AddFolderDialog");
    }
    */

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (selectedDueDate > 0) {
            calendar.setTimeInMillis(selectedDueDate);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);
                    selectedDueDate = selectedDate.getTimeInMillis();

                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    tvSelectedDate.setText(sdf.format(selectedDate.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void loadTask() {
        executorService.execute(() -> {
            currentTask = database.taskDao().getTaskById(taskId);
            if (currentTask != null) {
                // Load tags for this task
                List<Tag> taskTags = database.tagDao().getTagsForTaskSync(taskId);
                for (Tag tag : taskTags) {
                    selectedTagIds.add(tag.getId());
                }

                runOnUiThread(() -> {
                    etTitle.setText(currentTask.getTitle());
                    etDescription.setText(currentTask.getDescription());
                    if (currentTask.getTags() != null && !currentTask.getTags().isEmpty()) {
                        // Keep old tags field for backward compatibility, but hide it
                        if (etTags != null) {
                            etTags.setText(currentTask.getTags());
                        }
                    }
                    cbFavorite.setChecked(currentTask.isFavorite());

                    // Set selected folder
                    selectedFolderId = currentTask.getFolderId();
                    if (selectedFolderId > 0) {
                        for (int i = 0; i < folders.size(); i++) {
                            if (folders.get(i).getId() == selectedFolderId) {
                                spinnerFolder.setText(folders.get(i).getName(), false);
                                break;
                            }
                        }
                    }

                    // Update tag selection
                    tagAdapter.setSelectedTagIds(selectedTagIds);

                    String priority = "Trung bình";
                    switch (currentTask.getPriority()) {
                        case "HIGH":
                            priority = "Cao";
                            break;
                        case "MEDIUM":
                            priority = "Trung bình";
                            break;
                        case "LOW":
                            priority = "Thấp";
                            break;
                    }
                    spinnerPriority.setText(priority, false);

                    selectedDueDate = currentTask.getDueDate();
                    if (selectedDueDate > 0) {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        tvSelectedDate.setText(sdf.format(selectedDueDate));
                    }
                });
            }
        });
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Build tags string from selected tag IDs
        StringBuilder tagsBuilder = new StringBuilder();
        if (!selectedTagIds.isEmpty() && tags != null) {
            for (int tagId : selectedTagIds) {
                for (Tag tag : tags) {
                    if (tag.getId() == tagId) {
                        if (tagsBuilder.length() > 0) {
                            tagsBuilder.append(", ");
                        }
                        tagsBuilder.append(tag.getName());
                        break;
                    }
                }
            }
        }
        String tagsString = tagsBuilder.toString();

        String priorityText = spinnerPriority.getText().toString();
        boolean isFavorite = cbFavorite.isChecked();

        if (title.isEmpty()) {
            etTitle.setError("Vui lòng nhập tiêu đề");
            etTitle.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Vui lòng nhập mô tả");
            etDescription.requestFocus();
            return;
        }

        String priority = "MEDIUM";
        switch (priorityText) {
            case "Cao":
                priority = "HIGH";
                break;
            case "Trung bình":
                priority = "MEDIUM";
                break;
            case "Thấp":
                priority = "LOW";
                break;
        }

        btnSave.setEnabled(false);

        // Debug logging
        Log.d("AddEditTask", "Selected tag IDs: " + selectedTagIds);
        Log.d("AddEditTask", "Tags string to save: " + tagsString);

        String finalPriority = priority;
        executorService.execute(() -> {
            if (taskId == -1) {
                // Add new task
                Task newTask = new Task(sessionManager.getUserId(), title, description, finalPriority, selectedDueDate);
                newTask.setTags(tagsString);
                newTask.setFavorite(isFavorite);
                newTask.setFolderId(selectedFolderId);
                long newTaskId = database.taskDao().insert(newTask);

                // Save task-tag associations
                for (int tagId : selectedTagIds) {
                    database.tagDao().insertTaskTag(new TaskTag((int) newTaskId, tagId));
                    database.tagDao().updateUsageCount(tagId);
                }

                // Update folder task count
                if (selectedFolderId > 0) {
                    database.folderDao().updateTaskCount(selectedFolderId);
                }

                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.success_task_added), Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                // Update existing task
                int oldFolderId = currentTask.getFolderId(); // Store old folder ID

                currentTask.setTitle(title);
                currentTask.setDescription(description);
                currentTask.setPriority(finalPriority);
                currentTask.setTags(tagsString);
                currentTask.setFavorite(isFavorite);
                currentTask.setDueDate(selectedDueDate);
                currentTask.setFolderId(selectedFolderId);
                currentTask.setUpdatedAt(System.currentTimeMillis());
                database.taskDao().update(currentTask);

                // Update task-tag associations
                database.tagDao().deleteAllTagsForTask(taskId);
                for (int tagId : selectedTagIds) {
                    database.tagDao().insertTaskTag(new TaskTag(taskId, tagId));
                }

                // Update usage counts for all tags
                for (Tag tag : this.tags) {
                    database.tagDao().updateUsageCount(tag.getId());
                }

                // Update folder task counts
                // If task moved between folders, update both old and new folder counts
                if (oldFolderId != selectedFolderId) {
                    if (oldFolderId > 0) {
                        database.folderDao().updateTaskCount(oldFolderId); // Decrease old folder count
                    }
                    if (selectedFolderId > 0) {
                        database.folderDao().updateTaskCount(selectedFolderId); // Increase new folder count
                    }
                } else if (selectedFolderId > 0) {
                    // Task stayed in same folder, just refresh count to be safe
                    database.folderDao().updateTaskCount(selectedFolderId);
                }

                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.success_task_updated), Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
