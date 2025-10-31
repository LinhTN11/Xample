package com.example.xample.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.xample.R;
import com.example.xample.model.Folder;
import java.util.List;
import java.util.ArrayList;

public class FolderPagerAdapter extends RecyclerView.Adapter<FolderPagerAdapter.PageViewHolder> {

    private List<List<Folder>> folderPages;
    private OnFolderClickListener onFolderClickListener;

    public interface OnFolderClickListener {
        void onFolderClick(Folder folder);
    }

    public FolderPagerAdapter(OnFolderClickListener listener) {
        this.folderPages = new ArrayList<>();
        this.onFolderClickListener = listener;
    }

    public void setFolders(List<Folder> folders) {
        folderPages.clear();

        // Split folders into pages of 3 items each
        for (int i = 0; i < folders.size(); i += 3) {
            int endIndex = Math.min(i + 3, folders.size());
            folderPages.add(folders.subList(i, endIndex));
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.page_folders_vertical, parent, false);
        return new PageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
        List<Folder> pageFolders = folderPages.get(position);
        holder.bind(pageFolders, onFolderClickListener);
    }

    @Override
    public int getItemCount() {
        return folderPages.size();
    }

    public static class PageViewHolder extends RecyclerView.ViewHolder {
        private View folder1, folder2, folder3;

        public PageViewHolder(@NonNull View itemView) {
            super(itemView);
            folder1 = itemView.findViewById(R.id.folder1);
            folder2 = itemView.findViewById(R.id.folder2);
            folder3 = itemView.findViewById(R.id.folder3);
        }

        public void bind(List<Folder> folders, OnFolderClickListener listener) {
            // Bind folder 1
            if (folders.size() > 0) {
                bindFolderToView(folder1, folders.get(0), listener);
            } else {
                hideFolderView(folder1);
            }

            // Bind folder 2
            if (folders.size() > 1) {
                bindFolderToView(folder2, folders.get(1), listener);
            } else {
                hideFolderView(folder2);
            }

            // Bind folder 3
            if (folders.size() > 2) {
                bindFolderToView(folder3, folders.get(2), listener);
            } else {
                hideFolderView(folder3);
            }
        }

        private void bindFolderToView(View folderView, Folder folder, OnFolderClickListener listener) {
            folderView.setVisibility(View.VISIBLE);
            folderView.setAlpha(1.0f);

            TextView tvFolderName = folderView.findViewById(R.id.tvFolderName);
            TextView tvTaskCount = folderView.findViewById(R.id.tvTaskCount);
            TextView tvTaskBadge = folderView.findViewById(R.id.tvTaskBadge);
            ImageView ivFolderIcon = folderView.findViewById(R.id.ivFolderIcon);

            if (tvFolderName != null) tvFolderName.setText(folder.getName());
            if (tvTaskCount != null) {
                int taskCount = folder.getTaskCount();
                tvTaskCount.setText(taskCount + " công việc");
            }
            if (tvTaskBadge != null) {
                tvTaskBadge.setText(String.valueOf(folder.getTaskCount()));
            }
            if (ivFolderIcon != null) {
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
