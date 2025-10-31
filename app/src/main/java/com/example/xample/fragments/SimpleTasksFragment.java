package com.example.xample.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SimpleTasksFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        try {
            // Create a simple text view to test if basic fragment works
            TextView textView = new TextView(requireContext());
            textView.setText("Tasks Fragment - Testing Mode\nIf you see this, fragment loading works!");
            textView.setTextSize(16);
            textView.setPadding(32, 32, 32, 32);
            textView.setGravity(android.view.Gravity.CENTER);
            return textView;
        } catch (Exception e) {
            e.printStackTrace();
            // Ultimate fallback
            TextView errorView = new TextView(requireContext());
            errorView.setText("ERROR: " + e.getMessage());
            return errorView;
        }
    }
}
