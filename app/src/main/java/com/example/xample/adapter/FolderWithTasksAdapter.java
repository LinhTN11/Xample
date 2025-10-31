package com.example.xample.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.R;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Folder;
import com.example.xample.database.Task;

import java.util.ArrayList;
import java.util.List;

public class FolderWithTasksAdapter extends RecyclerView.Adapter<FolderWithTasksAdapter.FolderViewHolder> {

    private List<Folder> folders;
    private Context context;
    private AppDatabase database;
    private int userId;
    private TaskAdapter.OnTaskClickListener taskClickListener;
    private FragmentManager fragmentManager;

    public FolderWithTasksAdapter(Context context, List<Folder> folders, AppDatabase database, int userId, FragmentManager fragmentManager) {
        this.context = context;
        this.folders = folders;
        this.database = database;
        this.userId = userId;
        this.fragmentManager = fragmentManager;
    }

    public void setTaskClickListener(TaskAdapter.OnTaskClickListener listener) {
        this.taskClickListener = listener;
    }

    @NonNull
    @Override
    public FolderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_folder_with_simple_tasks, parent, false);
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
        private TextView tvFolderIcon, tvFolderName;
        private RecyclerView rvTasks;
        private TaskAdapter taskAdapter;

        public FolderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFolderIcon = itemView.findViewById(R.id.tvFolderIcon);
            tvFolderName = itemView.findViewById(R.id.tvFolderName);
            rvTasks = itemView.findViewById(R.id.rvTasks);

            // Setup nested RecyclerView for tasks
            rvTasks.setLayoutManager(new LinearLayoutManager(context));
            rvTasks.setNestedScrollingEnabled(false);
        }

        public void bind(Folder folder) {
            try {
                // Set folder header
                tvFolderIcon.setText(folder.getIcon() != null ? folder.getIcon() : "📁");
                tvFolderName.setText(folder.getName() != null ? folder.getName() : "Unnamed Folder");

                // Temporarily hide tasks to avoid crashes - show only folder headers for now
                rvTasks.setVisibility(View.GONE);

                // TODO: Implement task loading later when stable

            } catch (Exception e) {
                e.printStackTrace();
                // Fallback display
                tvFolderIcon.setText("📁");
                tvFolderName.setText("Error loading folder");
                rvTasks.setVisibility(View.GONE);
            }
        }
    }
}
