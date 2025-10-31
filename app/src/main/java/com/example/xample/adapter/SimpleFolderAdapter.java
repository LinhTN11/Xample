package com.example.xample.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.R;
import com.example.xample.database.Folder;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class SimpleFolderAdapter extends RecyclerView.Adapter<SimpleFolderAdapter.FolderViewHolder> {

    private List<Folder> folders;
    private Context context;
    private OnFolderClickListener listener;

    public interface OnFolderClickListener {
        void onFolderClick(Folder folder);
        void onFolderDelete(Folder folder);
    }

    public SimpleFolderAdapter(Context context, List<Folder> folders) {
        this.context = context;
        this.folders = folders;
    }

    public void setOnFolderClickListener(OnFolderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public FolderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_simple_folder, parent, false);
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
        private MaterialCardView cardView;

        public FolderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFolderIcon = itemView.findViewById(R.id.tvFolderIcon);
            tvFolderName = itemView.findViewById(R.id.tvFolderName);
            tvTaskCount = itemView.findViewById(R.id.tvTaskCount);
            cardView = (MaterialCardView) itemView;
        }

        public void bind(Folder folder) {
            // Set folder icon and name
            tvFolderIcon.setText(folder.getIcon() != null ? folder.getIcon() : "📁");
            tvFolderName.setText(folder.getName());
            tvTaskCount.setText(folder.getTaskCount() + " tasks");

            // Set folder color
            if (folder.getColor() != null) {
                try {
                    cardView.setCardBackgroundColor(Color.parseColor(folder.getColor()));
                } catch (Exception e) {
                    // Use default color if parsing fails
                }
            }

            // Set click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFolderClick(folder);
                }
            });

            // Set long click listener for delete
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onFolderDelete(folder);
                }
                return true;
            });
        }
    }
}
