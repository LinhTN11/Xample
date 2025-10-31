package com.example.xample.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.xample.R;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Task;
import com.example.xample.database.Tag;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskPreviewDialog extends DialogFragment {

    private static final String ARG_TASK_ID = "task_id";
    private Task task;
    private OnTaskEditListener listener;
    private AppDatabase database;

    public interface OnTaskEditListener {
        void onEdit(Task task);
    }

    public static TaskPreviewDialog newInstance(int taskId, OnTaskEditListener listener) {
        TaskPreviewDialog fragment = new TaskPreviewDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_TASK_ID, taskId);
        fragment.setArguments(args);
        fragment.listener = listener;
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        database = AppDatabase.getInstance(requireContext());

        if (getArguments() != null) {
            int taskId = getArguments().getInt(ARG_TASK_ID);
            // Load task from database on background thread
            new Thread(() -> {
                task = database.taskDao().getTaskById(taskId);
            }).start();
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        // Inflate layout
        android.view.LayoutInflater inflater = requireActivity().getLayoutInflater();
        android.view.View view = inflater.inflate(R.layout.dialog_task_preview, null);

        // Get views
        TextView previewTitle = view.findViewById(R.id.tvPreviewTitle);
        TextView previewDescription = view.findViewById(R.id.tvPreviewDescription);
        TextView previewPriority = view.findViewById(R.id.tvPreviewPriority);
        TextView previewDueDate = view.findViewById(R.id.tvPreviewDueDate);
        TextView previewTags = view.findViewById(R.id.tvPreviewTags);
        Button previewBtnEdit = view.findViewById(R.id.btnPreviewEdit);
        Button previewBtnClose = view.findViewById(R.id.btnPreviewClose);

        // Wait a bit for task to load, then populate views
        new Thread(() -> {
            try {
                Thread.sleep(100); // Brief delay to allow task to load
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (task != null) {
                requireActivity().runOnUiThread(() -> {
                    previewTitle.setText(task.getTitle());
                    previewDescription.setText(task.getDescription());

                    // Priority
                    String priorityText = "Trung bình";
                    switch (task.getPriority()) {
                        case "HIGH":
                            priorityText = "Cao";
                            break;
                        case "MEDIUM":
                            priorityText = "Trung bình";
                            break;
                        case "LOW":
                            priorityText = "Thấp";
                            break;
                    }
                    previewPriority.setText(priorityText);

                    // Due Date
                    if (task.getDueDate() > 0) {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                        previewDueDate.setText(sdf.format(new Date(task.getDueDate())));
                    } else {
                        previewDueDate.setText(getString(R.string.not_set));
                    }

                    // Tags - Filter out deleted tags
                    if (task.getTags() != null && !task.getTags().isEmpty()) {
                        new Thread(() -> {
                            try {
                                // Load all tags from database and filter to keep only valid ones
                                java.util.List<Tag> allTags = database.tagDao().getAllTagsByUserSync(task.getUserId());

                                // Parse tag names from task.getTags() and keep only if exists in database
                                String[] tagNames = task.getTags().split(",");
                                StringBuilder validTags = new StringBuilder();

                                for (String tagName : tagNames) {
                                    tagName = tagName.trim();
                                    // Check if this tag still exists in database
                                    boolean exists = false;
                                    for (Tag dbTag : allTags) {
                                        if (dbTag.getName().equals(tagName)) {
                                            exists = true;
                                            break;
                                        }
                                    }

                                    if (exists) {
                                        if (validTags.length() > 0) {
                                            validTags.append(", ");
                                        }
                                        validTags.append(tagName);
                                    }
                                }

                                String finalTags = validTags.length() > 0 ? validTags.toString() : getString(R.string.no_tags);
                                previewTags.setText(finalTags);
                            } catch (Exception e) {
                                e.printStackTrace();
                                previewTags.setText(getString(R.string.no_tags));
                            }
                        }).start();
                    } else {
                        previewTags.setText(getString(R.string.no_tags));
                    }
                });
            }
        }).start();

        // Button listeners
        previewBtnEdit.setOnClickListener(v -> {
            if (listener != null && task != null) {
                listener.onEdit(task);
            }
            dismiss();
        });

        previewBtnClose.setOnClickListener(v -> dismiss());

        builder.setView(view);
        return builder.create();
    }
}
