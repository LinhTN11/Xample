package com.example.xample.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.R;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Folder;
import com.example.xample.database.Task;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.FolderViewHolder> {

    private List<Folder> folders;
    private Context context;
    private OnFolderActionListener listener;

    public interface OnFolderActionListener {
        void onAddTask(Folder folder);
        void onFolderClick(Folder folder);
        AppDatabase getDatabase(); // Add this method to get database access
    }

    public FolderAdapter(Context context, List<Folder> folders) {
        this.context = context;
        this.folders = folders;
    }

    public void setOnFolderActionListener(OnFolderActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public FolderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_folder_with_tasks, parent, false);
        return new FolderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FolderViewHolder holder, int position) {
        Folder folder = folders.get(position);
        holder.bind(folder);
    }

    @Override
    public int getItemCount() {
        return folders.size();
    }

    public void updateFolders(List<Folder> newFolders) {
        this.folders = newFolders;
        notifyDataSetChanged();
    }

    class FolderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvFolderIcon, tvFolderName, tvTaskCount;
        private LinearLayout layoutTasks;
        private MaterialButton btnAddTask;
        private MaterialCardView cardView;

        public FolderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFolderIcon = itemView.findViewById(R.id.tvFolderIcon);
            tvFolderName = itemView.findViewById(R.id.tvFolderName);
            tvTaskCount = itemView.findViewById(R.id.tvTaskCount);
            layoutTasks = itemView.findViewById(R.id.layoutTasks);
            btnAddTask = itemView.findViewById(R.id.btnAddTask);
            cardView = (MaterialCardView) itemView;
        }

        public void bind(Folder folder) {
            // Set folder icon and name
            tvFolderIcon.setText(folder.getIcon() != null ? folder.getIcon() : "📁");
            tvFolderName.setText(folder.getName());

            // Set task count from folder
            int taskCount = folder.getTaskCount();
            tvTaskCount.setText(taskCount + " tasks");

            // Set folder color
            if (folder.getColor() != null) {
                try {
                    cardView.setCardBackgroundColor(Color.parseColor(folder.getColor()));
                } catch (Exception e) {
                    // Use default color if parsing fails
                }
            }

            // Clear previous tasks
            layoutTasks.removeAllViews();

            // Load tasks asynchronously if database is available
            if (listener != null && listener.getDatabase() != null) {
                // Get current user ID from SessionManager
                // We'll show recent tasks from this folder
                new Thread(() -> {
                    try {
                        List<Task> tasks = listener.getDatabase().taskDao()
                                .getTasksByFolderSync(folder.getUserId(), folder.getId());

                        // Update UI on main thread
                        if (context instanceof android.app.Activity) {
                            ((android.app.Activity) context).runOnUiThread(() -> {
                                addTasksToSchedule(tasks);
                            });
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        // Show empty state on error
                        if (context instanceof android.app.Activity) {
                            ((android.app.Activity) context).runOnUiThread(() -> {
                                showEmptyState();
                            });
                        }
                    }
                }).start();
            } else {
                showEmptyState();
            }

            // Set click listeners
            btnAddTask.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddTask(folder);
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFolderClick(folder);
                }
            });
        }

        private void addTasksToSchedule(List<Task> tasks) {
            if (tasks != null && !tasks.isEmpty()) {
                // Show max 3 tasks to keep it compact
                int maxTasks = Math.min(tasks.size(), 3);
                for (int i = 0; i < maxTasks; i++) {
                    addTaskToSchedule(tasks.get(i));
                }

                // Show "and X more" if there are more tasks
                if (tasks.size() > 3) {
                    TextView moreText = new TextView(context);
                    moreText.setText("và " + (tasks.size() - 3) + " tasks khác...");
                    moreText.setTextSize(11);
                    moreText.setTextColor(context.getColor(R.color.text_secondary));
                    moreText.setPadding(16, 8, 16, 8);
                    moreText.setTypeface(null, android.graphics.Typeface.ITALIC);
                    layoutTasks.addView(moreText);
                }
            } else {
                showEmptyState();
            }
        }

        private void showEmptyState() {
            TextView emptyText = new TextView(context);
            emptyText.setText("Chưa có tasks nào trong folder này");
            emptyText.setTextSize(12);
            emptyText.setTextColor(context.getColor(R.color.text_secondary));
            emptyText.setPadding(16, 16, 16, 16);
            emptyText.setGravity(android.view.Gravity.CENTER);
            layoutTasks.addView(emptyText);
        }


        private void addTaskToSchedule(Task task) {
            View taskView = LayoutInflater.from(context).inflate(R.layout.item_task_schedule, layoutTasks, false);

            TextView tvDayTime = taskView.findViewById(R.id.tvDayTime);
            TextView tvTaskTitle = taskView.findViewById(R.id.tvTaskTitle);
            FlexboxLayout flexboxTags = taskView.findViewById(R.id.flexboxTags);
            View viewStatus = taskView.findViewById(R.id.viewStatus);

            // Set day and time
            String dayTime = formatTaskDateTime(task.getDueDate());
            tvDayTime.setText(dayTime);

            // Set task title
            tvTaskTitle.setText(task.getTitle());

            // Set status color
            int statusColor;
            if (task.isCompleted()) {
                statusColor = context.getColor(R.color.md_theme_light_tertiary);
            } else if (task.getDueDate() < System.currentTimeMillis()) {
                statusColor = context.getColor(R.color.md_theme_light_error);
            } else {
                statusColor = context.getColor(R.color.md_theme_light_primary);
            }
            viewStatus.setBackgroundColor(statusColor);

            // Add tags (simplified for now)
            // You can enhance this to show actual tags from TaskTag relationship

            layoutTasks.addView(taskView);
        }

        private String formatTaskDateTime(long timestamp) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(timestamp);

            Calendar today = Calendar.getInstance();

            // Format day
            String day;
            if (isSameDay(calendar, today)) {
                day = "Hôm nay";
            } else {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
                if (isSameDay(calendar, today)) {
                    day = "Ngày mai";
                } else {
                    calendar.setTimeInMillis(timestamp);
                    String[] days = {"CN", "T2", "T3", "T4", "T5", "T6", "T7"};
                    day = days[calendar.get(Calendar.DAY_OF_WEEK) - 1];
                }
            }

            // Format time
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String time = timeFormat.format(new Date(timestamp));

            return day + "\n" + time;
        }

        private boolean isSameDay(Calendar cal1, Calendar cal2) {
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                   cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
        }
    }
}
