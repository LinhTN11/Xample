package com.example.xample.dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.example.xample.R;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Tag;
import com.example.xample.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddTagDialog extends DialogFragment {

    private EditText etTagName;
    private OnTagAddedListener listener;
    private ExecutorService executorService;
    private AppDatabase database;
    private SessionManager sessionManager;

    public interface OnTagAddedListener {
        void onTagAdded(Tag tag);
    }

    public void setOnTagAddedListener(OnTagAddedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_tag, null);

        etTagName = view.findViewById(R.id.etTagName);
        database = AppDatabase.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());
        executorService = Executors.newSingleThreadExecutor();

        builder.setView(view)
                .setTitle("Thêm nhãn mới")
                .setPositiveButton("Thêm", (dialog, id) -> {
                    String tagName = etTagName.getText().toString().trim();
                    if (!tagName.isEmpty()) {
                        addTag(tagName);
                    } else {
                        Toast.makeText(requireContext(), "Vui lòng nhập tên nhãn", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", (dialog, id) -> dismiss());

        return builder.create();
    }

    private void addTag(String tagName) {
        executorService.execute(() -> {
            int userId = sessionManager.getUserId();

            // Check if tag already exists
            Tag existingTag = database.tagDao().getTagByName(userId, tagName);
            if (existingTag != null) {
                requireActivity().runOnUiThread(() -> {
                    if (listener != null) {
                        listener.onTagAdded(existingTag);
                    }
                    Toast.makeText(requireContext(), "Đã chọn nhãn có sẵn", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            // Create new tag with default color
            Tag tag = new Tag(userId, tagName, "#03DAC5");
            long tagId = database.tagDao().insert(tag);
            tag.setId((int) tagId);

            requireActivity().runOnUiThread(() -> {
                if (listener != null) {
                    listener.onTagAdded(tag);
                }
                Toast.makeText(requireContext(), "Đã thêm nhãn", Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}

