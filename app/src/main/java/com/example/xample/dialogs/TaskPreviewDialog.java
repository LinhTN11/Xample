package com.example.xample.dialogs;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.xample.R;
import com.example.xample.database.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Dialog để xem preview thông tin chi tiết của task
 */
public class TaskPreviewDialog extends DialogFragment {

    private static final String ARG_TASK = "task";
    private Task task;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onEdit(Task task);
        void onDelete(Task task);
        void onDismiss();
    }

    public static TaskPreviewDialog newInstance(Task task) {
        TaskPreviewDialog dialog = new TaskPreviewDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_TASK, task);
        dialog.setArguments(args);
        return dialog;
    }

    public void setOnTaskActionListener(OnTaskActionListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.FullScreenDialogStyle);
        if (getArguments() != null) {
            task = (Task) getArguments().getSerializable(ARG_TASK);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_task_preview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (task == null) {
            dismiss();
            return;
        }

        try {
            // Setup click on background to dismiss
            view.setOnClickListener(v -> dismiss());

            // Prevent card clicks from dismissing
            View cardContent = view.findViewById(R.id.cardContent);
            if (cardContent != null) {
                cardContent.setOnClickListener(v -> {
                    // Do nothing - prevent click from propagating to background
                });
            }

            // Khởi tạo các view
            TextView tvTitle = view.findViewById(R.id.tvPreviewTitle);
            TextView tvDescription = view.findViewById(R.id.tvPreviewDescription);
            TextView tvPriority = view.findViewById(R.id.tvPreviewPriority);
            TextView tvDueDate = view.findViewById(R.id.tvPreviewDueDate);
            TextView tvTags = view.findViewById(R.id.tvPreviewTags);
            TextView tvStatus = view.findViewById(R.id.tvPreviewStatus);
            ImageButton btnClose = view.findViewById(R.id.btnPreviewClose);
            Button btnEdit = view.findViewById(R.id.btnPreviewEdit);
            Button btnDelete = view.findViewById(R.id.btnPreviewDelete);

            // Debug logging
            Log.d("TaskPreviewDialog", "tvTags is null: " + (tvTags == null));
            if (tvTags == null) {
                Log.e("TaskPreviewDialog", "tvPreviewTags not found in layout!");
            }

            // Gán dữ liệu
            if (tvTitle != null) tvTitle.setText(task.getTitle());
            if (tvDescription != null) tvDescription.setText(task.getDescription());

            // Thiết lập màu sắc cho priority badge dựa trên mức độ ưu tiên
            String priority = task.getPriority();
            String displayPriority = "";

            if (priority != null && tvPriority != null) {
                switch (priority.toUpperCase()) {
                    case "HIGH":
                        displayPriority = getString(R.string.priority_high);
                        tvPriority.setBackgroundResource(R.drawable.priority_badge_high);
                        tvPriority.setTextColor(getResources().getColor(R.color.priority_high_text, null));
                        break;
                    case "MEDIUM":
                        displayPriority = getString(R.string.priority_medium);
                        tvPriority.setBackgroundResource(R.drawable.priority_badge_medium);
                        tvPriority.setTextColor(getResources().getColor(R.color.priority_medium_text, null));
                        break;
                    case "LOW":
                        displayPriority = getString(R.string.priority_low);
                        tvPriority.setBackgroundResource(R.drawable.priority_badge_low);
                        tvPriority.setTextColor(getResources().getColor(R.color.priority_low_text, null));
                        break;
                    default:
                        displayPriority = priority;
                        tvPriority.setBackgroundResource(R.drawable.priority_badge_minimal);
                        tvPriority.setTextColor(getResources().getColor(R.color.text_secondary, null));
                        break;
                }
                tvPriority.setText(displayPriority);
            }

            if (tvDueDate != null) {
                if (task.getDueDate() > 0) {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    tvDueDate.setText(sdf.format(new Date(task.getDueDate())));
                } else {
                    tvDueDate.setText("Không có");
                }
            }

            // Display tags with better handling - filter out deleted tags
            if (tvTags != null) {
                String tags = task.getTags();
                Log.d("TaskPreviewDialog", "Task tags: " + tags);
                if (tags != null && !tags.trim().isEmpty()) {
                    // Load all tags from database and filter to keep only valid ones
                    new Thread(() -> {
                        try {
                            com.example.xample.database.AppDatabase database =
                                com.example.xample.database.AppDatabase.getInstance(requireContext());
                            com.example.xample.utils.SessionManager session =
                                new com.example.xample.utils.SessionManager(requireContext());
                            int userId = session.getUserId();

                            java.util.List<com.example.xample.database.Tag> allTags =
                                database.tagDao().getAllTagsByUserSync(userId);

                            // Parse tag names from task.getTags() and keep only if exists in database
                            String[] tagNames = tags.split(",");
                            StringBuilder validTags = new StringBuilder();

                            for (String tagName : tagNames) {
                                tagName = tagName.trim();
                                // Check if this tag still exists in database
                                boolean exists = false;
                                for (com.example.xample.database.Tag dbTag : allTags) {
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

                            String finalTags = validTags.length() > 0 ? validTags.toString() : null;
                            requireActivity().runOnUiThread(() -> {
                                if (finalTags != null && !finalTags.isEmpty()) {
                                    tvTags.setText(finalTags);
                                } else {
                                    tvTags.setText("Không có");
                                }
                            });
                        } catch (Exception e) {
                            Log.e("TaskPreviewDialog", "Error filtering tags", e);
                            requireActivity().runOnUiThread(() -> tvTags.setText("Không có"));
                        }
                    }).start();
                } else {
                    tvTags.setText("Không có");
                }
            }

            if (tvStatus != null) {
                tvStatus.setText(task.isCompleted() ? "Đã hoàn thành" : "Chưa hoàn thành");
            }

            // Xử lý sự kiện click
            if (btnClose != null) {
                btnClose.setOnClickListener(v -> dismiss());
            }
            if (btnEdit != null) {
                btnEdit.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEdit(task);
                    }
                    dismiss();
                });
            }
            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onDelete(task);
                    }
                    dismiss();
                });
            }
        } catch (Exception e) {
            Log.e("TaskPreviewDialog", "Error initializing dialog views", e);
            // Prevent crash: dismiss dialog and notify host
            dismissAllowingStateLoss();
            if (listener != null) {
                listener.onDismiss();
            }
        }
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (listener != null) {
            listener.onDismiss();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        android.app.Dialog dialog = getDialog();
        if (dialog != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }
}
