package com.example.xample.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.xample.R;
import com.example.xample.database.Folder;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddFolderDialog extends DialogFragment {

    private TextInputEditText etFolderName;
    private FlexboxLayout layoutIcons, layoutColors;
    private TextView tvSelectedIcon;
    private View viewSelectedColor;

    private String selectedIcon = "📁";
    private String selectedColor = "#E3F2FD";

    private OnFolderCreatedListener listener;

    public interface OnFolderCreatedListener {
        void onFolderCreated(String name, String icon, String color);
    }

    public static AddFolderDialog newInstance() {
        return new AddFolderDialog();
    }

    public void setOnFolderCreatedListener(OnFolderCreatedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_folder, null);

        initViews(view);
        setupIconSelection();
        setupColorSelection();

        builder.setView(view)
                .setTitle("Tạo Folder Mới")
                .setPositiveButton("Tạo", (dialog, id) -> {
                    String name = etFolderName.getText().toString().trim();
                    if (!TextUtils.isEmpty(name) && listener != null) {
                        listener.onFolderCreated(name, selectedIcon, selectedColor);
                    }
                })
                .setNegativeButton("Hủy", (dialog, id) -> dismiss());

        return builder.create();
    }

    private void initViews(View view) {
        etFolderName = view.findViewById(R.id.etFolderName);
        layoutIcons = view.findViewById(R.id.layoutIcons);
        layoutColors = view.findViewById(R.id.layoutColors);
        tvSelectedIcon = view.findViewById(R.id.tvSelectedIcon);
        viewSelectedColor = view.findViewById(R.id.viewSelectedColor);

        // Set initial selection
        if (tvSelectedIcon != null) {
            tvSelectedIcon.setText(selectedIcon);
        }
        if (viewSelectedColor != null) {
            viewSelectedColor.setBackgroundColor(Color.parseColor(selectedColor));
        }
    }

    private void setupIconSelection() {
        String[] icons = {"📁", "📚", "💼", "🎯", "📊", "⭐", "🔥", "💡", "🏆", "📝", "🎨", "🚀"};

        for (String icon : icons) {
            TextView iconView = new TextView(getContext());
            iconView.setText(icon);
            iconView.setTextSize(16);
            iconView.setBackgroundResource(R.drawable.circle_background);
            iconView.setClickable(true);
            iconView.setFocusable(true);
            iconView.setGravity(android.view.Gravity.CENTER);
            iconView.setIncludeFontPadding(false);

            iconView.setOnClickListener(v -> {
                selectedIcon = icon;
                if (tvSelectedIcon != null) {
                    tvSelectedIcon.setText(selectedIcon);
                }
                updateIconSelection(iconView);
            });

            // Set fixed size để icon nằm chính giữa
            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                52, 52
            );
            params.setMargins(10, 10, 10, 10);
            iconView.setLayoutParams(params);

            layoutIcons.addView(iconView);
        }
    }

    private void setupColorSelection() {
        String[] colors = {
            "#E3F2FD", "#F3E5F5", "#E8F5E8", "#FFF3E0",
            "#FCE4EC", "#E0F2F1", "#F9FBE7", "#FFF8E1",
            "#E1F5FE", "#F1F8E9", "#FDE7F3", "#EFEBE9"
        };

        for (String color : colors) {
            View colorView = new View(getContext());
            colorView.setBackgroundColor(Color.parseColor(color));
            colorView.setTag(color);

            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(56, 56);
            params.setMargins(10, 10, 10, 10);
            colorView.setLayoutParams(params);
            colorView.setClickable(true);
            colorView.setFocusable(true);

            colorView.setOnClickListener(v -> {
                selectedColor = color;
                if (viewSelectedColor != null) {
                    viewSelectedColor.setBackgroundColor(Color.parseColor(selectedColor));
                }
                updateColorSelection(colorView);
            });

            layoutColors.addView(colorView);
        }
    }

    private void updateColorSelection(View selectedView) {
        // Reset all colors - remove stroke effect
        for (int i = 0; i < layoutColors.getChildCount(); i++) {
            View child = layoutColors.getChildAt(i);
            String colorTag = (String) child.getTag();
            if (colorTag != null) {
                child.setBackgroundColor(Color.parseColor(colorTag));
            }
            child.setScaleX(1.0f);
            child.setScaleY(1.0f);
        }
        // Add border to selected color with animation
        android.view.animation.Animation anim = android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.scale_up);
        selectedView.startAnimation(anim);

        // Create a GradientDrawable with border for visual feedback
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(10);
        drawable.setColor(Color.parseColor((String) selectedView.getTag()));
        drawable.setStroke(3, Color.parseColor("#2196F3"));
        selectedView.setBackground(drawable);
    }

    private void updateIconSelection(TextView selectedView) {
        // Reset all icon backgrounds to default
        for (int i = 0; i < layoutIcons.getChildCount(); i++) {
            View child = layoutIcons.getChildAt(i);
            child.setBackgroundResource(R.drawable.circle_background);
            if (child.getAnimation() != null) {
                child.getAnimation().cancel();
            }
            child.setScaleX(1.0f);
            child.setScaleY(1.0f);
        }
        // Highlight selected with animation
        selectedView.setBackgroundResource(R.drawable.circle_background_minimal);
        android.view.animation.Animation anim = android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.scale_up);
        selectedView.startAnimation(anim);
    }
}
