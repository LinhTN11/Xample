package com.example.xample.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.AddEditTaskActivity;
import com.example.xample.MainActivity;
import com.example.xample.R;
import com.example.xample.adapters.FolderVerticalAdapter;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Folder;
import com.example.xample.database.Tag;
import com.example.xample.database.Task;
import com.example.xample.dialog.AddFolderDialog;
import com.example.xample.dialog.AddTagDialog;
import com.example.xample.utils.SessionManager;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class DashboardFragment extends Fragment implements FolderVerticalAdapter.OnFolderClickListener {

    private TextView tvTotalTasks, tvActiveTasks, tvCompletedTasks, tvUpcomingTasks;
    private TextView tvWelcome, tvMotivation, tvEmptyFolders;
    private CardView cardAllTasks, cardActiveTasks, cardCompletedTasks, cardFavoriteTasks;

    // New components for folders and tags
    private RecyclerView rvFolders;
    private TextInputEditText etSearchFolder;
    private MaterialButton btnAddFolder, btnAddTag;
    private FlexboxLayout flexboxTags;
    private FolderVerticalAdapter folderAdapter;
    private List<Folder> allFolders = new ArrayList<>();

    private AppDatabase database;
    private SessionManager sessionManager;
    private int userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        try {
            View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

            sessionManager = new SessionManager(requireContext());
            database = AppDatabase.getInstance(requireContext());
            userId = sessionManager.getUserId();

            initViews(view);
            setupFolders();
            setupTags();
            loadStatistics();
            setupClickListeners();

            return view;
        } catch (Exception e) {
            e.printStackTrace();
            // Return an empty view in case of error
            return new View(requireContext());
        }
    }

    private void initViews(View view) {
        try {
            tvWelcome = view.findViewById(R.id.tvWelcome);
            tvMotivation = view.findViewById(R.id.tvMotivation);
            tvTotalTasks = view.findViewById(R.id.tvTotalTasks);
            tvActiveTasks = view.findViewById(R.id.tvActiveTasks);
            tvCompletedTasks = view.findViewById(R.id.tvCompletedTasks);
            tvUpcomingTasks = view.findViewById(R.id.tvUpcomingTasks);

            cardAllTasks = view.findViewById(R.id.cardAllTasks);
            cardActiveTasks = view.findViewById(R.id.cardActiveTasks);
            cardCompletedTasks = view.findViewById(R.id.cardCompletedTasks);
            cardFavoriteTasks = view.findViewById(R.id.cardFavoriteTasks);

            // New views for folders and tags
            rvFolders = view.findViewById(R.id.rvFolders);
            etSearchFolder = view.findViewById(R.id.etSearchFolder);
            tvEmptyFolders = view.findViewById(R.id.tvEmptyFolders);
            btnAddFolder = view.findViewById(R.id.btnAddFolder);

            // Tags section views
            View tagsSection = view.findViewById(R.id.includeTagsSection);
            btnAddTag = tagsSection.findViewById(R.id.btnAddTag);
            flexboxTags = tagsSection.findViewById(R.id.flexboxTags);

            // Set welcome message
            String greeting = getGreeting();
            tvWelcome.setText(greeting + ", " + sessionManager.getUserName() + "!");

            // Set motivation
            String[] motivations = {
                "Hãy hoàn thành mục tiêu hôm nay!",
                "Mỗi bước nhỏ đều quan trọng!",
                "Bạn làm rất tốt!",
                "Hôm nay là ngày tuyệt vời!",
                "Tiếp tục phát huy!"
            };
            tvMotivation.setText(motivations[(int) (Math.random() * motivations.length)]);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupFolders() {
        try {
            // Make sure views are properly initialized
            if (rvFolders == null || getContext() == null) {
                return;
            }

            // Create and setup adapter
            // Correctly creating the adapter with a list and a click listener.
            folderAdapter = new FolderVerticalAdapter(new ArrayList<>(), this);

            rvFolders.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvFolders.setAdapter(folderAdapter);

            // Search functionality
            etSearchFolder.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchFolders(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Load folders from database
        loadFolders();

        // Add folder button click - create dialog for new folder name
        btnAddFolder.setOnClickListener(v -> showAddFolderDialog());
    }

    private void showAddFolderDialog() {
        AddFolderDialog dialog = AddFolderDialog.newInstance();
        dialog.setOnFolderCreatedListener((name, icon, color) -> {
            // Create new folder with selected icon and color
            onFolderCreated(name, icon, color);
        });
        dialog.show(getChildFragmentManager(), "AddFolderDialog");
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(etSearchFolder.getWindowToken(), 0);
    }

    private void setupTags() {
        loadTags();
        btnAddTag.setOnClickListener(v -> showAddTagDialog());
    }

    private void loadFolders() {
        try {
            database.folderDao().getFoldersByUser(userId).observe(getViewLifecycleOwner(), folders -> {
                if (folders != null) {
                    allFolders = folders;
                    searchFolders(etSearchFolder.getText().toString());
                    // Show/hide empty state
                    if (folders.isEmpty()) {
                        rvFolders.setVisibility(View.GONE);
                        tvEmptyFolders.setVisibility(View.VISIBLE);
                    } else {
                        rvFolders.setVisibility(View.VISIBLE);
                        tvEmptyFolders.setVisibility(View.GONE);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTags() {
        database.tagDao().getTagsByUser(userId).observe(getViewLifecycleOwner(), tags -> {
            if (tags != null) {
                updateTagsDisplay(tags);
            }
        });
    }

    private void updateTagsDisplay(List<Tag> tags) {
        flexboxTags.removeAllViews();

        for (Tag tag : tags) {
            // Inflate the chip layout
            View chipView = LayoutInflater.from(getContext()).inflate(R.layout.item_tag_chip, flexboxTags, false);
            com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) chipView;

            // Get task count for this tag
            new Thread(() -> {
                int taskCount = database.tagDao().getTaskCountForTag(tag.getId());

                requireActivity().runOnUiThread(() -> {
                    // Display tag name with count
                    chip.setText(tag.getName() + " (" + taskCount + ")");

                    // Set tag color
                    try {
                        chip.setChipBackgroundColorResource(android.R.color.transparent);
                        chip.setChipStrokeWidth(2f);
                        chip.setChipStrokeColor(
                            android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.parseColor(tag.getColor())
                            )
                        );
                        chip.setTextColor(android.graphics.Color.parseColor(tag.getColor()));
                    } catch (Exception e) {
                        // Use default color
                    }

                    // Click to filter tasks by this tag
                    chip.setOnClickListener(v -> {
                        ((MainActivity) requireActivity()).navigateToTasks("TAG_" + tag.getId(), -1, -1);
                    });

                    // Long click to delete tag
                    chip.setOnLongClickListener(v -> {
                        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                .setTitle("Xóa tag")
                                .setMessage("Bạn có chắc muốn xóa tag \"" + tag.getName() + "\"?")
                                .setPositiveButton("Xóa", (dialog, which) -> {
                                    new Thread(() -> {
                                        database.tagDao().delete(tag);
                                    }).start();
                                })
                                .setNegativeButton("Hủy", null)
                                .show();
                        return true;
                    });
                });
            }).start();

            flexboxTags.addView(chip);
        }
    }

    private void searchFolders(String query) {
        try {
            List<Folder> filteredFolders = new ArrayList<>();

            for (Folder folder : allFolders) {
                if (folder.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredFolders.add(folder);
                }
            }

            folderAdapter.updateFolders(filteredFolders);

            if (!query.isEmpty() && !filteredFolders.isEmpty()) {
                rvFolders.smoothScrollToPosition(0);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddTagDialog() {
        AddTagDialog dialog = AddTagDialog.newInstance();
        dialog.setOnTagCreatedListener((name, color) -> {
            // Create new tag
            Tag tag = new Tag(userId, name, color);
            new Thread(() -> {
                database.tagDao().insert(tag);
            }).start();
        });
        dialog.show(getChildFragmentManager(), "AddTagDialog");
    }

    public void onFolderCreated(String name, String icon, String color) {
        // Create new folder
        Folder folder = new Folder(userId, name, color, icon);
        new Thread(() -> {
            database.folderDao().insert(folder);
        }).start();
    }


    @Override
    public void onFolderClick(Folder folder) {
        ((MainActivity) requireActivity()).navigateToTasks("ALL", folder.getId(), -1);
    }

    @Override
    public void onFolderDelete(Folder folder) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Xóa folder")
                .setMessage("Bạn có chắc muốn xóa folder \"" + folder.getName() + "\"? Các task trong folder sẽ không bị xóa.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    new Thread(() -> {
                        database.folderDao().delete(folder);
                    }).start();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void setupClickListeners() {
        cardAllTasks.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateToTasks("ALL", -1, -1));
        cardActiveTasks.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateToTasks("ACTIVE", -1, -1));
        cardCompletedTasks.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateToTasks("COMPLETED", -1, -1));
        cardFavoriteTasks.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateToTasks("FAVORITE", -1, -1));
    }

    private void loadStatistics() {
        try {
            // Calculate end time for upcoming tasks (7 days from now)
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR, 7);
            long sevenDaysLaterMillis = calendar.getTimeInMillis();

            // Total tasks
            database.taskDao().getAllTasksByUser(userId).observe(getViewLifecycleOwner(), tasks -> {
                if (tasks != null) tvTotalTasks.setText(String.valueOf(tasks.size()));
            });

            // Active tasks
            database.taskDao().getActiveTasksByUser(userId).observe(getViewLifecycleOwner(), tasks -> {
                if (tasks != null) tvActiveTasks.setText(String.valueOf(tasks.size()));
            });

            // Completed tasks
            database.taskDao().getCompletedTasksByUser(userId).observe(getViewLifecycleOwner(), tasks -> {
                if (tasks != null) tvCompletedTasks.setText(String.valueOf(tasks.size()));
            });

            // Upcoming tasks (due in next 7 days)
            database.taskDao().getUpcomingTaskCount(userId, sevenDaysLaterMillis).observe(getViewLifecycleOwner(), count -> {
                if (count != null) tvUpcomingTasks.setText(String.valueOf(count));
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getGreeting() {
        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);

        if (timeOfDay >= 0 && timeOfDay < 12) {
            return "Chào buổi sáng";
        } else if (timeOfDay >= 12 && timeOfDay < 16) {
            return "Chào buổi chiều";
        } else if (timeOfDay >= 16 && timeOfDay < 21) {
            return "Chào buổi tối";
        } else {
            return "Chào buổi tối";
        }
    }

    // Unused methods from previous ViewPager implementation
    private void setupClickListeners(View view) {}
    private void updateFolderIndicator(int position) {}
    private LiveData<List<Task>> getTasksForFolder(int folderId) { return null; }
    private void updateTaskCount(int folderId, TextView textView) {}
}
