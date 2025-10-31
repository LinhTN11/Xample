package com.example.xample.dialog;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.xample.R;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.textfield.TextInputEditText;

public class AddTagDialog extends DialogFragment {

    private TextInputEditText etTagName;
    private FlexboxLayout layoutColors;
    private View viewSelectedColor;

    private String selectedColor = "#2196F3";

    private OnTagCreatedListener listener;

    public interface OnTagCreatedListener {
        void onTagCreated(String name, String color);
    }

    public static AddTagDialog newInstance() {
        return new AddTagDialog();
    }

    public void setOnTagCreatedListener(OnTagCreatedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_tag, null);

        initViews(view);
        setupColorSelection();

        builder.setView(view)
                .setTitle("Tạo Tag Mới")
                .setPositiveButton("Tạo", (dialog, id) -> {
                    String name = etTagName.getText().toString().trim();
                    if (!TextUtils.isEmpty(name) && listener != null) {
                        listener.onTagCreated(name, selectedColor);
                    }
                })
                .setNegativeButton("Hủy", (dialog, id) -> dismiss());

        return builder.create();
    }

    private void initViews(View view) {
        etTagName = view.findViewById(R.id.etTagName);
        layoutColors = view.findViewById(R.id.layoutColors);
        viewSelectedColor = view.findViewById(R.id.viewSelectedColor);

        // Set initial selection
        viewSelectedColor.setBackgroundColor(Color.parseColor(selectedColor));
    }

    private void setupColorSelection() {
        String[] colors = {
            "#2196F3", "#4CAF50", "#FF9800", "#F44336",
            "#9C27B0", "#00BCD4", "#FFEB3B", "#795548",
            "#607D8B", "#E91E63", "#3F51B5", "#009688"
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
        drawable.setStroke(3, Color.parseColor("#1976D2"));
        selectedView.setBackground(drawable);
    }
}
