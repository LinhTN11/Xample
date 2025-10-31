package com.example.xample.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.R;
import com.example.xample.database.Task;
import com.example.xample.dialogs.TaskPreviewDialog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> tasks;
    private OnTaskClickListener listener;
    private FragmentManager fragmentManager;
    private int lastPosition = -1;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
        void onTaskComplete(Task task);
        void onTaskDelete(Task task);
        void onTaskPreview(Task task);
    }

    public TaskAdapter(Context context, List<Task> tasks, OnTaskClickListener listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
    }

    public TaskAdapter(Context context, List<Task> tasks, OnTaskClickListener listener, FragmentManager fragmentManager) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
        this.fragmentManager = fragmentManager;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription());

        // Format date
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.tvDueDate.setText(sdf.format(new Date(task.getCreatedAt())));

        // Set priority color
        int priorityColor;
        switch (task.getPriority().toUpperCase()) {
            case "HIGH":
                priorityColor = context.getResources().getColor(R.color.priority_high, null);
                break;
            case "MEDIUM":
                priorityColor = context.getResources().getColor(R.color.priority_medium, null);
                break;
            case "LOW":
                priorityColor = context.getResources().getColor(R.color.priority_low, null);
                break;
            default:
                priorityColor = context.getResources().getColor(R.color.priority_medium, null);
        }
        holder.priorityIndicator.setBackgroundColor(priorityColor);

        // Show completed state
        if (task.isCompleted()) {
            holder.cardView.setAlpha(0.6f);
            holder.cbCompleted.setChecked(true);
        } else {
            holder.cardView.setAlpha(1.0f);
            holder.cbCompleted.setChecked(false);
        }

        // Click listeners
        holder.taskContent.setOnClickListener(v -> showTaskPreview(task));
        holder.cbCompleted.setOnClickListener(v -> listener.onTaskComplete(task));
        holder.btnDelete.setOnClickListener(v -> listener.onTaskDelete(task));
        holder.btnEdit.setOnClickListener(v -> listener.onTaskClick(task));

        // Animation
        setAnimation(holder.itemView, position);
    }

    private void showTaskPreview(Task task) {
        if (fragmentManager != null) {
            TaskPreviewDialog dialog = TaskPreviewDialog.newInstance(task);
            // Map dialog actions to adapter listener properly
            dialog.setOnTaskActionListener(new TaskPreviewDialog.OnTaskActionListener() {
                @Override
                public void onEdit(Task t) {
                    // When user taps Edit in the preview, open edit screen via onTaskClick
                    if (listener != null) {
                        listener.onTaskClick(t);
                    }
                }

                @Override
                public void onDelete(Task t) {
                    if (listener != null) {
                        listener.onTaskDelete(t);
                    }
                }

                @Override
                public void onDismiss() {
                    // Optional: do something when dialog is dismissed
                }
            });

            try {
                // Avoid IllegalStateException when state is already saved
                if (!fragmentManager.isStateSaved()) {
                    dialog.show(fragmentManager, "TaskPreviewDialog");
                } else {
                    fragmentManager.beginTransaction().add(dialog, "TaskPreviewDialog").commitAllowingStateLoss();
                }
            } catch (Exception e) {
                Log.e("TaskAdapter", "Failed to show TaskPreviewDialog", e);
                // fallback to host to handle preview if dialog failed
                if (listener != null) listener.onTaskPreview(task);
            }
        } else {
            // Fallback if fragmentManager is not available
            if (listener != null) {
                listener.onTaskPreview(task);
            }
        }
    }

    private void setAnimation(View viewToAnimate, int position) {
        if (position > lastPosition) {
            viewToAnimate.startAnimation(AnimationUtils.loadAnimation(context, android.R.anim.slide_in_left));
            lastPosition = position;
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvDescription, tvDueDate;
        View priorityIndicator;
        ImageButton btnEdit, btnDelete;
        android.widget.CheckBox cbCompleted;
        LinearLayout taskContent;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            priorityIndicator = itemView.findViewById(R.id.priorityIndicator);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);
            taskContent = itemView.findViewById(R.id.taskContent);
        }
    }
}
