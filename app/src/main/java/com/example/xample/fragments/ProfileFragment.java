package com.example.xample.fragments;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.xample.LoginActivity;
import com.example.xample.R;
import com.example.xample.database.AppDatabase;
import com.example.xample.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail, tvTotalTasks, tvCompletedTasks, tvAvatar;
    private ImageView ivAvatar;
    private MaterialSwitch switchDarkMode;
    private Button btnLogout, btnDeleteAccount;
    private MaterialCardView cardEditProfile;
    private FloatingActionButton btnChangeAvatar;

    private SessionManager sessionManager;
    private AppDatabase database;
    private int userId;

    // Available avatar emojis
    private final String[] avatarEmojis = {
        "👤", "😀", "😎", "🤓", "😇", "🥳",
        "🤩", "😊", "🙂", "😍", "🤗", "😌",
        "👨", "👩", "🧑", "👦", "👧", "🧒",
        "👨‍💼", "👩‍💼", "👨‍🎓", "👩‍🎓", "🧑‍🎓", "👨‍💻",
        "👩‍💻", "🧑‍💻", "🐶", "🐱", "🐭", "🐹",
        "🐰", "🦊", "🐻", "🐼", "🐨", "🦁"
    };

    // Activity result launchers
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(requireContext());
        database = AppDatabase.getInstance(requireContext());
        userId = sessionManager.getUserId();

        setupActivityResultLaunchers();
        initViews(view);
        loadUserInfo();
        setupClickListeners();

        return view;
    }

    private void setupActivityResultLaunchers() {
        // Gallery launcher
        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        loadImageFromUri(imageUri);
                    }
                }
            }
        );

        // Camera launcher
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        if (imageBitmap != null) {
                            loadImageFromBitmap(imageBitmap);
                        }
                    }
                }
            }
        );

        // Permission launcher
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (!isGranted) {
                    Toast.makeText(requireContext(), "Cần quyền truy cập để chọn ảnh", Toast.LENGTH_SHORT).show();
                }
            }
        );
    }

    private void initViews(View view) {
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvAvatar = view.findViewById(R.id.tvAvatar);
        ivAvatar = view.findViewById(R.id.ivAvatar);
        tvTotalTasks = view.findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = view.findViewById(R.id.tvCompletedTasks);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnDeleteAccount = view.findViewById(R.id.btnDeleteAccount);
        cardEditProfile = view.findViewById(R.id.cardEditProfile);
        btnChangeAvatar = view.findViewById(R.id.btnChangeAvatar);

        // Set initial dark mode switch state
        switchDarkMode.setChecked(sessionManager.isDarkMode());

        // Make ImageView circular with clipping
        ivAvatar.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        ivAvatar.setClipToOutline(true);

        // Load saved avatar
        loadSavedAvatar();
    }

    private void loadSavedAvatar() {
        // Load avatar from database
        new Thread(() -> {
            com.example.xample.database.User user = database.userDao().getUserById(userId);
            if (user != null && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    String avatarType = user.getAvatarType();
                    String avatarData = user.getAvatar();

                    if ("image".equals(avatarType) && avatarData != null && !avatarData.isEmpty() && !avatarData.equals("👤")) {
                        // Load image from base64
                        try {
                            byte[] decodedString = Base64.decode(avatarData, Base64.DEFAULT);
                            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

                            // Scale bitmap to ImageView size for crisp display
                            if (decodedByte != null) {
                                int targetSize = 256; // High resolution for crisp display
                                Bitmap scaledBitmap = Bitmap.createScaledBitmap(decodedByte, targetSize, targetSize, true);
                                ivAvatar.setImageBitmap(scaledBitmap);
                            }

                            ivAvatar.setVisibility(View.VISIBLE);
                            tvAvatar.setVisibility(View.GONE);
                        } catch (Exception e) {
                            // If failed, show emoji
                            tvAvatar.setVisibility(View.VISIBLE);
                            ivAvatar.setVisibility(View.GONE);
                            tvAvatar.setText(avatarData != null && !avatarData.isEmpty() ? avatarData : "👤");
                        }
                    } else {
                        // Show emoji
                        tvAvatar.setVisibility(View.VISIBLE);
                        ivAvatar.setVisibility(View.GONE);
                        tvAvatar.setText(avatarData != null && !avatarData.isEmpty() ? avatarData : "👤");
                    }
                });
            }
        }).start();
    }

    private void loadUserInfo() {
        tvName.setText(sessionManager.getUserName());
        tvEmail.setText(sessionManager.getUserEmail());

        // Load statistics
        database.taskDao().getAllTasksByUser(userId).observe(getViewLifecycleOwner(), tasks -> {
            if (tasks != null) {
                tvTotalTasks.setText(String.valueOf(tasks.size()));

                // Count completed tasks
                int completed = 0;
                for (com.example.xample.database.Task task : tasks) {
                    if (task.isCompleted()) {
                        completed++;
                    }
                }
                tvCompletedTasks.setText(String.valueOf(completed));
            }
        });
    }

    private void setupClickListeners() {
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save the preference first
            sessionManager.setDarkMode(isChecked);

            // Apply the theme change
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnLogout.setOnClickListener(v -> showLogoutDialog());

        btnDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());

        cardEditProfile.setOnClickListener(v -> showEditProfileDialog());

        btnChangeAvatar.setOnClickListener(v -> showAvatarSelectionDialog());
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa tài khoản")
                .setMessage("Bạn có chắc muốn xóa tài khoản? Hành động này không thể hoàn tác!")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    deleteAccount();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteAccount() {
        new Thread(() -> {
            // Delete all user data
            database.taskDao().deleteAllTasksByUser(userId);
            database.userDao().deleteUser(userId);

            // Clear session and navigate to login
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    sessionManager.logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                    Toast.makeText(requireContext(), "Tài khoản đã được xóa", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);

        // Get views from dialog
        com.google.android.material.textfield.TextInputEditText etFullName = dialogView.findViewById(R.id.etFullName);
        com.google.android.material.textfield.TextInputEditText etEmail = dialogView.findViewById(R.id.etEmail);
        com.google.android.material.textfield.TextInputEditText etCurrentPassword = dialogView.findViewById(R.id.etCurrentPassword);
        com.google.android.material.textfield.TextInputEditText etNewPassword = dialogView.findViewById(R.id.etNewPassword);
        com.google.android.material.textfield.TextInputEditText etConfirmNewPassword = dialogView.findViewById(R.id.etConfirmNewPassword);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        // Load current user data
        new Thread(() -> {
            com.example.xample.database.User user = database.userDao().getUserById(userId);
            if (user != null && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    etFullName.setText(user.getFullName());
                    etEmail.setText(user.getEmail());
                });
            }
        }).start();

        AlertDialog dialog = builder.create();

        // Set dialog background to transparent to show rounded corners
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String currentPassword = etCurrentPassword.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();
            String confirmNewPassword = etConfirmNewPassword.getText().toString().trim();

            // Validate input
            if (fullName.isEmpty() || email.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate email format
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(), getString(R.string.error_invalid_email), Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate password change if user wants to change password
            if (!currentPassword.isEmpty() || !newPassword.isEmpty() || !confirmNewPassword.isEmpty()) {
                if (currentPassword.isEmpty()) {
                    Toast.makeText(requireContext(), "Vui lòng nhập mật khẩu hiện tại", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
                    Toast.makeText(requireContext(), "Vui lòng nhập mật khẩu mới", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!newPassword.equals(confirmNewPassword)) {
                    Toast.makeText(requireContext(), getString(R.string.error_new_password_mismatch), Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPassword.length() < 6) {
                    Toast.makeText(requireContext(), "Mật khẩu mới phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Update user information in database
            new Thread(() -> {
                com.example.xample.database.User user = database.userDao().getUserById(userId);

                if (user != null) {
                    // Verify current password if changing password
                    if (!currentPassword.isEmpty() && !user.getPassword().equals(currentPassword)) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), getString(R.string.error_current_password_wrong), Toast.LENGTH_SHORT).show();
                            });
                        }
                        return;
                    }

                    // Check if email is already used by another user
                    if (!email.equals(user.getEmail())) {
                        com.example.xample.database.User existingUser = database.userDao().getUserByEmail(email);
                        if (existingUser != null && existingUser.getId() != userId) {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    Toast.makeText(requireContext(), getString(R.string.error_email_exists), Toast.LENGTH_SHORT).show();
                                });
                            }
                            return;
                        }
                    }

                    // Update profile information
                    database.userDao().updateProfile(userId, fullName, email);

                    // Update password if changed
                    if (!currentPassword.isEmpty() && !newPassword.isEmpty()) {
                        database.userDao().updatePassword(userId, newPassword);
                    }

                    // Update session
                    sessionManager.updateUserInfo(fullName, email);

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            // Update UI
                            tvName.setText(fullName);
                            tvEmail.setText(email);

                            Toast.makeText(requireContext(), getString(R.string.success_profile_updated), Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        });
                    }
                }
            }).start();
        });

        dialog.show();
    }

    private void showAvatarSelectionDialog() {
        String[] options = {
            getString(R.string.take_photo),
            getString(R.string.choose_from_gallery),
            getString(R.string.choose_emoji_avatar)
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(getString(R.string.change_avatar));

        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Take photo
                    checkCameraPermissionAndTakePhoto();
                    break;
                case 1: // Choose from gallery
                    checkStoragePermissionAndPickImage();
                    break;
                case 2: // Choose emoji
                    showEmojiSelectionDialog();
                    break;
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showEmojiSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(getString(R.string.choose_emoji));

        builder.setItems(avatarEmojis, (dialog, which) -> {
            String selectedEmoji = avatarEmojis[which];
            tvAvatar.setText(selectedEmoji);
            tvAvatar.setVisibility(View.VISIBLE);
            ivAvatar.setVisibility(View.GONE);

            // Save to database
            new Thread(() -> {
                database.userDao().updateAvatar(userId, selectedEmoji, "emoji");
            }).start();
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void checkStoragePermissionAndPickImage() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(requireContext(), permission)
                == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            permissionLauncher.launch(permission);
        }
    }

    private void checkCameraPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
            cameraLauncher.launch(intent);
        } else {
            Toast.makeText(requireContext(), "Không tìm thấy ứng dụng camera", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadImageFromUri(Uri imageUri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) {
                inputStream.close();
            }
            loadImageFromBitmap(bitmap);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể tải ảnh", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void loadImageFromBitmap(Bitmap bitmap) {
        try {
            // Resize bitmap to higher quality
            int maxSize = 512; // Increased from 200 for better quality
            float ratio = Math.min(
                (float) maxSize / bitmap.getWidth(),
                (float) maxSize / bitmap.getHeight()
            );
            int width = Math.round(ratio * bitmap.getWidth());
            int height = Math.round(ratio * bitmap.getHeight());

            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);

            // Convert to base64 using PNG for lossless compression
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            resizedBitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String encodedImage = Base64.encodeToString(byteArray, Base64.DEFAULT);

            // Display image
            ivAvatar.setImageBitmap(resizedBitmap);
            ivAvatar.setVisibility(View.VISIBLE);
            tvAvatar.setVisibility(View.GONE);

            // Save to database
            new Thread(() -> {
                database.userDao().updateAvatar(userId, encodedImage, "image");
            }).start();

        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể xử lý ảnh", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}

