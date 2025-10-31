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

import java.util.List;

public class NumberedFolderAdapter extends RecyclerView.Adapter<NumberedFolderAdapter.FolderViewHolder> {

    private Context context;
    private List<Folder> folders;
    private OnFolderClickListener listener;

    public interface OnFolderClickListener {
        void onFolderClick(Folder folder);
        void onFolderDelete(Folder folder);
    }

    public NumberedFolderAdapter(Context context, List<Folder> folders) {
        this.context = context;
        this.folders = folders;
    }

    public void setOnFolderClickListener(OnFolderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public FolderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_folder_numbered, parent, false);
        return new FolderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FolderViewHolder holder, int position) {
        Folder folder = folders.get(position);

        // Set folder number
        holder.tvFolderNumber.setText(String.valueOf(position + 1));

        // Set folder info
        holder.tvFolderIcon.setText(folder.getIcon());
        holder.tvFolderName.setText(folder.getName());
        holder.tvTaskCount.setText(folder.getTaskCount() + " công việc");

        // Handle click events
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFolderClick(folder);
            }
        });

        // Setup more options menu
        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.btnMore);
            popup.getMenu().add("Xóa thư mục");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Xóa thư mục")) {
                    if (listener != null) {
                        listener.onFolderDelete(folder);
                    }
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return folders != null ? folders.size() : 0;
    }

    public void updateFolders(List<Folder> newFolders) {
        this.folders = newFolders;
        notifyDataSetChanged();
    }

    static class FolderViewHolder extends RecyclerView.ViewHolder {
        TextView tvFolderNumber;
        TextView tvFolderIcon;
        TextView tvFolderName;
        TextView tvTaskCount;
        ImageView btnMore;

        FolderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFolderNumber = itemView.findViewById(R.id.tvFolderNumber);
            tvFolderIcon = itemView.findViewById(R.id.tvFolderIcon);
            tvFolderName = itemView.findViewById(R.id.tvFolderName);
            tvTaskCount = itemView.findViewById(R.id.tvTaskCount);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}
