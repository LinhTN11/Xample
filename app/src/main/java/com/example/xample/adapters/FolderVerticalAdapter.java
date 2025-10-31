package com.example.xample.adapters;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.xample.R;
import com.example.xample.database.Folder; // Use the database entity
import java.util.List;
import java.util.ArrayList;

public class FolderVerticalAdapter extends RecyclerView.Adapter<FolderVerticalAdapter.FolderViewHolder> {

    private List<Folder> folders;
    private OnFolderClickListener onFolderClickListener;

    // Define the click listener interface
    public interface OnFolderClickListener {
        void onFolderClick(Folder folder);
        void onFolderDelete(Folder folder);
    }

    public FolderVerticalAdapter(List<Folder> folders, OnFolderClickListener listener) {
        this.folders = folders;
        this.onFolderClickListener = listener;
    }

    @NonNull
    @Override
    public FolderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_folder_vertical, parent, false);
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

    // Method to update adapter data
    public void updateFolders(List<Folder> newFolders) {
        this.folders = newFolders;
        notifyDataSetChanged();
    }

    public class FolderViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivFolderIcon;
        private TextView tvFolderName;
        private TextView tvTaskCount;
        private TextView tvTaskBadge;

        public FolderViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFolderIcon = itemView.findViewById(R.id.ivFolderIcon);
            tvFolderName = itemView.findViewById(R.id.tvFolderName);
            tvTaskCount = itemView.findViewById(R.id.tvTaskCount);
            tvTaskBadge = itemView.findViewById(R.id.tvTaskBadge);
        }

        public void bind(Folder folder) {
            tvFolderName.setText(folder.getName());

            // Task count is not available in the database.Folder entity based on DashboardFragment
            // So hide these views
            tvTaskCount.setVisibility(View.GONE);
            tvTaskBadge.setVisibility(View.GONE);

            // Set folder icon color
            if (!TextUtils.isEmpty(folder.getColor())) {
                try {
                    ivFolderIcon.setColorFilter(Color.parseColor(folder.getColor()));
                } catch (IllegalArgumentException e) {
                    // Set a default color if parsing fails
                    ivFolderIcon.setColorFilter(Color.GRAY);
                }
            } else {
                ivFolderIcon.setColorFilter(Color.GRAY); // Default color
            }

            itemView.setOnClickListener(v -> {
                if (onFolderClickListener != null) {
                    onFolderClickListener.onFolderClick(folder);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (onFolderClickListener != null) {
                    onFolderClickListener.onFolderDelete(folder);
                    return true;
                }
                return false;
            });
        }
    }
}
