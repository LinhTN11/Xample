package com.example.xample;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.xample.fragments.DashboardFragment;
import com.example.xample.fragments.ProfileFragment;
import com.example.xample.fragments.SimpleTasksFragment;
import com.example.xample.fragments.TasksFragment;
import com.example.xample.fragments.TestTasksFragment;
import com.example.xample.utils.CrashDebugger;
import com.example.xample.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sessionManager = new SessionManager(this);

        // Apply saved dark mode preference before setting content view
        if (sessionManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        // Check if logged in
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Set default fragment
        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        // Setup bottom navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            CrashDebugger.logStep("Bottom navigation item selected: " + itemId);

            if (itemId == R.id.nav_dashboard) {
                CrashDebugger.logStep("Creating DashboardFragment");
                fragment = new DashboardFragment();
            } else if (itemId == R.id.nav_tasks) {
                CrashDebugger.logStep("Creating TasksFragment (restored - should work now)");
                fragment = TasksFragment.newInstance("ACTIVE");
            } else if (itemId == R.id.nav_profile) {
                CrashDebugger.logStep("Creating ProfileFragment");
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                CrashDebugger.logStep("Loading fragment: " + fragment.getClass().getSimpleName());
                loadFragment(fragment);
                return true;
            }
            CrashDebugger.logError("Navigation", new Exception("No fragment created for itemId: " + itemId));
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        try {
            CrashDebugger.logStep("Starting fragment transaction for: " + fragment.getClass().getSimpleName());
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            CrashDebugger.logSuccess("Fragment transaction completed");
        } catch (Exception e) {
            CrashDebugger.logError("loadFragment", e);
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void navigateToTasks(String filter, int folderId, int taskId) {
        // Switch to tasks tab
        bottomNavigationView.setSelectedItemId(R.id.nav_tasks);

        // Load TasksFragment with parameters
        Fragment fragment = TasksFragment.newInstance(filter, folderId, taskId);
        loadFragment(fragment);
    }
}
