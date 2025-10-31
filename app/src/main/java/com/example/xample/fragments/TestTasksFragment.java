package com.example.xample.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.xample.R;
import com.example.xample.utils.CrashDebugger;

public class TestTasksFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        CrashDebugger.logStep("TestTasksFragment.onCreateView() START");

        try {
            CrashDebugger.logStep("Attempting to inflate fragment_tasks layout");
            CrashDebugger.logUserInfo(requireContext());
            CrashDebugger.logMemoryUsage();

            // Try to inflate the real layout first
            View view = inflater.inflate(R.layout.fragment_tasks, container, false);
            CrashDebugger.logSuccess("Layout inflation successful");

            // Hide problematic components and show simple content
            CrashDebugger.logStep("Hiding problematic views");

            View layoutFoldersSection = view.findViewById(R.id.layoutFoldersSection);
            if (layoutFoldersSection != null) {
                layoutFoldersSection.setVisibility(View.GONE);
                CrashDebugger.logSuccess("Hidden layoutFoldersSection");
            }

            View recyclerView = view.findViewById(R.id.recyclerViewTasks);
            if (recyclerView != null) {
                recyclerView.setVisibility(View.GONE);
                CrashDebugger.logSuccess("Hidden recyclerViewTasks");
            }

            View emptyStateLayout = view.findViewById(R.id.emptyStateLayout);
            if (emptyStateLayout != null) {
                emptyStateLayout.setVisibility(View.VISIBLE);
                CrashDebugger.logSuccess("Shown emptyStateLayout");

                // Find and modify the empty state text
                TextView emptyText = emptyStateLayout.findViewById(R.id.tvEmptyText);
                if (emptyText != null) {
                    emptyText.setText("✅ TEST MODE: Tasks Fragment Layout Loaded Successfully!\n\n" +
                            "✅ Layout inflation: OK\n" +
                            "✅ View finding: OK\n" +
                            "✅ Text setting: OK\n\n" +
                            "The crash is likely in:\n" +
                            "- Database setup\n" +
                            "- Adapter creation\n" +
                            "- Fragment lifecycle\n\n" +
                            "Check logs for more details.");
                    CrashDebugger.logSuccess("Updated empty state text");
                }
            }

            CrashDebugger.logSuccess("TestTasksFragment.onCreateView() COMPLETED");
            return view;

        } catch (Exception e) {
            CrashDebugger.logError("TestTasksFragment.onCreateView()", e);

            // Fallback to programmatic layout
            CrashDebugger.logStep("Creating fallback programmatic layout");

            LinearLayout layout = new LinearLayout(requireContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(32, 32, 32, 32);

            TextView title = new TextView(requireContext());
            title.setText("❌ Tasks Fragment - CRASH DEBUG MODE");
            title.setTextSize(18);
            title.setPadding(0, 0, 0, 16);
            layout.addView(title);

            TextView error = new TextView(requireContext());
            error.setText("❌ Layout inflation failed!\n\n" +
                         "Error: " + e.getMessage() + "\n\n" +
                         "This means the issue is in:\n" +
                         "- XML layout syntax\n" +
                         "- Resource references\n" +
                         "- Missing dependencies\n\n" +
                         "Stack trace logged to console.");
            error.setTextSize(14);
            layout.addView(error);

            CrashDebugger.logStep("Fallback layout created");
            return layout;
        }
    }
}
