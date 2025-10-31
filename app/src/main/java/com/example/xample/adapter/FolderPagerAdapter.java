package com.example.xample.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.R;
import com.example.xample.database.Folder;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class FolderPagerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int FOLDERS_PER_PAGE = 3;

    private Context context;
    private List<Folder> allFolders;
    private OnFolderClickListener listener;

    public interface OnFolderClickListener {
        void onFolderClick(Folder folder);
        void onFolderDelete(Folder folder);
    }

    public FolderPagerAdapter(Context context, List<Folder> folders) {
        this.context = context;
        this.allFolders = folders != null ? folders : new ArrayList<>();
    }

    public void setOnFolderClickListener(OnFolderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.page_folders_vertical, parent, false);
        return new FolderPageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        int startIndex = position * FOLDERS_PER_PAGE;
        List<Folder> pageItems = getPageItems(startIndex);
        ((FolderPageViewHolder) holder).bind(pageItems);
    }

    @Override
    public int getItemCount() {
        return (int) Math.ceil((double) allFolders.size() / FOLDERS_PER_PAGE);
    }

    private List<Folder> getPageItems(int startIndex) {
        List<Folder> pageItems = new ArrayList<>();
        for (int i = 0; i < FOLDERS_PER_PAGE && (startIndex + i) < allFolders.size(); i++) {
            pageItems.add(allFolders.get(startIndex + i));
        }
        return pageItems;
    }

    public void updateFolders(List<Folder> newFolders) {
        this.allFolders = newFolders != null ? newFolders : new ArrayList<>();
        notifyDataSetChanged();
    }

    private class FolderPageViewHolder extends RecyclerView.ViewHolder {
        private View folder1, folder2, folder3;

        FolderPageViewHolder(@NonNull View itemView) {
            super(itemView);
            folder1 = itemView.findViewById(R.id.folder1);
            folder2 = itemView.findViewById(R.id.folder2);
            folder3 = itemView.findViewById(R.id.folder3);
        }

        void bind(List<Folder> folders) {
            // Bind folder 1
            if (folders.size() > 0) {
                bindFolderToView(folder1, folders.get(0));
            } else {
                hideFolderView(folder1);
            }

            // Bind folder 2
            if (folders.size() > 1) {
                bindFolderToView(folder2, folders.get(1));
            } else {
                hideFolderView(folder2);
            }

            // Bind folder 3
            if (folders.size() > 2) {
                bindFolderToView(folder3, folders.get(2));
            } else {
                hideFolderView(folder3);
            }
        }

        private void bindFolderToView(View folderView, Folder folder) {
            folderView.setVisibility(View.VISIBLE);
            folderView.setAlpha(1.0f);

            TextView tvFolderName = folderView.findViewById(R.id.tvFolderName);
            TextView tvTaskCount = folderView.findViewById(R.id.tvTaskCount);
            TextView tvTaskBadge = folderView.findViewById(R.id.tvTaskBadge);
            ImageView ivFolderIcon = folderView.findViewById(R.id.ivFolderIcon);

            tvFolderName.setText(folder.getName());
            int taskCount = folder.getTaskCount();
            tvTaskCount.setText(taskCount + " công việc");
            tvTaskBadge.setText(String.valueOf(taskCount));

            // Set folder icon
            if (folder.getIcon() != null && !folder.getIcon().isEmpty()) {
                // You can set icon based on folder.getIcon()
            } else {
                ivFolderIcon.setImageResource(R.drawable.ic_folder);
            }

            folderView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFolderClick(folder);
                }
            });
        }

        private void hideFolderView(View folderView) {
            folderView.setVisibility(View.INVISIBLE);
            folderView.setAlpha(0.3f);
            folderView.setOnClickListener(null);
        }
    }

}
