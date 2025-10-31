package com.example.xample.utils;

import android.content.Context;
import android.util.Log;

public class CrashDebugger {
    private static final String TAG = "CRASH_DEBUG";

    public static void logStep(String step) {
        Log.d(TAG, "=== STEP: " + step + " ===");
    }

    public static void logError(String step, Exception e) {
        Log.e(TAG, "ERROR in " + step + ": " + e.getMessage(), e);
    }

    public static void logSuccess(String step) {
        Log.d(TAG, "SUCCESS: " + step);
    }

    public static void logUserInfo(Context context) {
        try {
            SessionManager session = new SessionManager(context);
            Log.d(TAG, "User logged in: " + session.isLoggedIn());
            Log.d(TAG, "User ID: " + session.getUserId());
            Log.d(TAG, "User name: " + session.getUserName());
        } catch (Exception e) {
            Log.e(TAG, "Error getting user info: " + e.getMessage(), e);
        }
    }

    public static void logMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        long maxMemory = runtime.maxMemory();
        Log.d(TAG, "Memory usage: " + (usedMemory / 1024 / 1024) + "MB / " + (maxMemory / 1024 / 1024) + "MB");
    }
}
