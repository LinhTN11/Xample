package com.example.xample.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.R;
import com.example.xample.database.Task;
import com.example.xample.model.FolderWithTasks;
import com.example.xample.fragments.TasksFragment;

import java.util.ArrayList;
import java.util.List;

public class FolderExpandableAdapter extends RecyclerView.Adapter<FolderExpandableAdapter.FolderViewHolder> {

    private Context context;
    private List<FolderWithTasks> folderWithTasksList;
    private TaskAdapter.OnTaskClickListener taskClickListener;
    private FragmentManager fragmentManager;

    public FolderExpandableAdapter(Context context, List<FolderWithTasks> folderWithTasksList,
                                 TaskAdapter.OnTaskClickListener taskClickListener, FragmentManager fragmentManager) {
        this.context = context;
        this.folderWithTasksList = folderWithTasksList != null ? folderWithTasksList : new ArrayList<>();
        this.taskClickListener = taskClickListener;
        this.fragmentManager = fragmentManager;
    }

    @NonNull
    @Override
    public FolderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_folder_expandable, parent, false);
        return new FolderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FolderViewHolder holder, int position) {
        FolderWithTasks folderWithTasks = folderWithTasksList.get(position);

        // Auto expand folder if it matches target folder ID
        if (TasksFragment.targetFolderId != -1 &&
            folderWithTasks.getFolder() != null &&
            folderWithTasks.getFolder().getId() == TasksFragment.targetFolderId) {
            folderWithTasks.setExpanded(true);
        }

        holder.bind(folderWithTasks);
    }

    @Override
    public int getItemCount() {
        return folderWithTasksList.size();
    }

    public void setFolderWithTasks(List<FolderWithTasks> folderWithTasksList) {
        this.folderWithTasksList = folderWithTasksList != null ? folderWithTasksList : new ArrayList<>();
        notifyDataSetChanged();
    }

    class FolderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvFolderIcon;
        private TextView tvFolderName;
        private TextView tvTaskCount;
        private ImageView ivExpandCollapse;
        private LinearLayout layoutFolderHeader;
        private LinearLayout layoutTasksContainer;
        private RecyclerView rvFolderTasks;
        private TaskAdapter taskAdapter;

        public FolderViewHolder(@NonNull View itemView) {
            super(itemView);

            tvFolderIcon = itemView.findViewById(R.id.tvFolderIcon);
            tvFolderName = itemView.findViewById(R.id.tvFolderName);
            tvTaskCount = itemView.findViewById(R.id.tvTaskCount);
            ivExpandCollapse = itemView.findViewById(R.id.ivExpandCollapse);
            layoutFolderHeader = itemView.findViewById(R.id.layoutFolderHeader);
            layoutTasksContainer = itemView.findViewById(R.id.layoutTasksContainer);
            rvFolderTasks = itemView.findViewById(R.id.rvFolderTasks);

            // Setup tasks RecyclerView
            taskAdapter = new TaskAdapter(context, new ArrayList<>(), taskClickListener, fragmentManager);
            rvFolderTasks.setLayoutManager(new LinearLayoutManager(context));
            rvFolderTasks.setAdapter(taskAdapter);
            rvFolderTasks.setNestedScrollingEnabled(false);
        }

        public void bind(FolderWithTasks folderWithTasks) {
            // Set folder info
            tvFolderIcon.setText(folderWithTasks.getFolderIcon());
            tvFolderName.setText(folderWithTasks.getFolderName());

            int taskCount = folderWithTasks.getTaskCount();
            String taskCountText = taskCount + " công việc";
            tvTaskCount.setText(taskCountText);

            // Set tasks to adapter
            taskAdapter.setTasks(folderWithTasks.getTasks());

            // Set expand/collapse state
            updateExpandCollapseState(folderWithTasks.isExpanded(), false);

            // Handle click to expand/collapse
            layoutFolderHeader.setOnClickListener(v -> {
                boolean currentlyExpanded = folderWithTasks.isExpanded();
                folderWithTasks.setExpanded(!currentlyExpanded);
                updateExpandCollapseState(!currentlyExpanded, true);
            });
        }

    private void updateExpandCollapseState(boolean isExpanded, boolean animate) {
            if (animate) {
                // Animate icon rotation smoothly with spring effect
                ObjectAnimator iconRotation = ObjectAnimator.ofFloat(ivExpandCollapse, "rotation",
                    isExpanded ? 0f : 180f, isExpanded ? 180f : 0f);
                iconRotation.setDuration(300);
                iconRotation.setInterpolator(new android.view.animation.OvershootInterpolator(2.0f));
                iconRotation.start();

                // Animate container with custom animations
                if (isExpanded) {
                    layoutTasksContainer.setVisibility(View.VISIBLE);
                    android.view.animation.Animation slideDown = android.view.animation.AnimationUtils
                        .loadAnimation(context, R.anim.slide_down);
                    slideDown.setAnimationListener(new android.view.animation.Animation.AnimationListener() {
                        @Override
                        public void onAnimationStart(android.view.animation.Animation animation) {}

                        @Override
                        public void onAnimationEnd(android.view.animation.Animation animation) {
                            layoutTasksContainer.setVisibility(View.VISIBLE);
                        }

                        @Override
                        public void onAnimationRepeat(android.view.animation.Animation animation) {}
                    });
                    layoutTasksContainer.startAnimation(slideDown);
                } else {
                    android.view.animation.Animation slideUp = android.view.animation.AnimationUtils
                        .loadAnimation(context, R.anim.slide_up);
                    slideUp.setAnimationListener(new android.view.animation.Animation.AnimationListener() {
                        @Override
                        public void onAnimationStart(android.view.animation.Animation animation) {}

                        @Override
                        public void onAnimationEnd(android.view.animation.Animation animation) {
                            layoutTasksContainer.setVisibility(View.GONE);
                        }

                        @Override
                        public void onAnimationRepeat(android.view.animation.Animation animation) {}
                    });
                    layoutTasksContainer.startAnimation(slideUp);
                }
            } else {
                // Set state without animation
                ivExpandCollapse.setRotation(isExpanded ? 180f : 0f);
                layoutTasksContainer.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
            }

            // Update icon with fade effect
            ivExpandCollapse.animate()
                .alpha(0f)
                .setDuration(150)
                .withEndAction(() -> {
                    ivExpandCollapse.setImageResource(isExpanded ? R.drawable.ic_expand_less : R.drawable.ic_expand_more);
                    ivExpandCollapse.animate()
                        .alpha(1f)
                        .setDuration(150)
                        .start();
                })
                .start();
        }
    }
}
