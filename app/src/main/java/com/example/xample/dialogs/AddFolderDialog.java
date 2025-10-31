package com.example.xample.dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.example.xample.R;
import com.example.xample.database.AppDatabase;
import com.example.xample.database.Folder;
import com.example.xample.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddFolderDialog extends DialogFragment {

    private EditText etFolderName;
    private OnFolderAddedListener listener;
    private ExecutorService executorService;
    private AppDatabase database;
    private SessionManager sessionManager;

    public interface OnFolderAddedListener {
        void onFolderAdded(Folder folder);
    }

    public void setOnFolderAddedListener(OnFolderAddedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_folder, null);

        etFolderName = view.findViewById(R.id.etFolderName);
        database = AppDatabase.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());
        executorService = Executors.newSingleThreadExecutor();

        builder.setView(view)
                .setTitle("Thêm thư mục mới")
                .setPositiveButton("Thêm", (dialog, id) -> {
                    String folderName = etFolderName.getText().toString().trim();
                    if (!folderName.isEmpty()) {
                        addFolder(folderName);
                    } else {
                        Toast.makeText(requireContext(), "Vui lòng nhập tên thư mục", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", (dialog, id) -> dismiss());

        return builder.create();
    }

    private void addFolder(String folderName) {
        executorService.execute(() -> {
            int userId = sessionManager.getUserId();

            // Check if folder already exists
            Folder existingFolder = database.folderDao().getFolderByName(userId, folderName);
            if (existingFolder != null) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Thư mục đã tồn tại", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            // Create new folder with default color
            Folder folder = new Folder(userId, folderName, "#6200EE", "folder");
            long folderId = database.folderDao().insert(folder);
            folder.setId((int) folderId);

            requireActivity().runOnUiThread(() -> {
                if (listener != null) {
                    listener.onFolderAdded(folder);
                }
                Toast.makeText(requireContext(), "Đã thêm thư mục", Toast.LENGTH_SHORT).show();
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

