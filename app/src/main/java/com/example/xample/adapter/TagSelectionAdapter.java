package com.example.xample.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xample.R;
import com.example.xample.database.Tag;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TagSelectionAdapter extends RecyclerView.Adapter<TagSelectionAdapter.TagViewHolder> {

    private List<Tag> tags;
    private Set<Integer> selectedTagIds;
    private Context context;
    private OnTagSelectionChangeListener listener;

    public interface OnTagSelectionChangeListener {
        void onTagSelectionChanged(Set<Integer> selectedTagIds);
    }

    public TagSelectionAdapter(Context context, OnTagSelectionChangeListener listener) {
        this.context = context;
        this.tags = new ArrayList<>();
        this.selectedTagIds = new HashSet<>();
        this.listener = listener;
    }

    public void setTags(List<Tag> tags) {
        this.tags = tags;
        notifyDataSetChanged();
    }

    public void setSelectedTagIds(Set<Integer> selectedTagIds) {
        this.selectedTagIds = selectedTagIds;
        notifyDataSetChanged();
    }

    public Set<Integer> getSelectedTagIds() {
        return selectedTagIds;
    }

    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tag_chip, parent, false);
        return new TagViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {
        Tag tag = tags.get(position);
        holder.bind(tag);
    }

    @Override
    public int getItemCount() {
        return tags.size();
    }

    class TagViewHolder extends RecyclerView.ViewHolder {
        private Chip chip;

        public TagViewHolder(@NonNull View itemView) {
            super(itemView);
            chip = itemView.findViewById(R.id.tagChip);
        }

        public void bind(Tag tag) {
            chip.setText(tag.getName());
            chip.setChecked(selectedTagIds.contains(tag.getId()));

            // Set chip color
            try {
                int color = Color.parseColor(tag.getColor());
                chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(color));
            } catch (Exception e) {
                // Use default color if parsing fails
            }

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedTagIds.add(tag.getId());
                } else {
                    selectedTagIds.remove(tag.getId());
                }

                if (listener != null) {
                    listener.onTagSelectionChanged(selectedTagIds);
                }
            });
        }
    }
}

