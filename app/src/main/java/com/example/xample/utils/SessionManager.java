package com.example.xample.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "TaskMasterSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_DARK_MODE = "darkMode";
    private static final String KEY_USER_AVATAR = "userAvatar";
    private static final String KEY_AVATAR_TYPE = "avatarType";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void createLoginSession(int userId, String userName, String userEmail) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_USER_EMAIL, userEmail);
        editor.commit(); // Use commit() for immediate write
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public void logout() {
        editor.clear();
        editor.commit(); // Use commit() instead of apply() to ensure immediate write
    }

    // Dark mode preference methods
    public void setDarkMode(boolean isDarkMode) {
        editor.putBoolean(KEY_DARK_MODE, isDarkMode);
        editor.commit(); // Use commit() for immediate write
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    // Avatar preference methods
    public void saveUserAvatar(String avatar, String type) {
        int userId = getUserId();
        editor.putString(KEY_USER_AVATAR + "_" + userId, avatar);
        editor.putString(KEY_AVATAR_TYPE + "_" + userId, type); // "emoji" or "image"
        editor.commit(); // Use commit() for immediate write
    }

    public String getUserAvatar() {
        int userId = getUserId();
        return prefs.getString(KEY_USER_AVATAR + "_" + userId, "👤"); // Default to person icon
    }

    public String getAvatarType() {
        int userId = getUserId();
        return prefs.getString(KEY_AVATAR_TYPE + "_" + userId, "emoji"); // Default to emoji
    }

    // Update user info in session
    public void updateUserInfo(String userName, String userEmail) {
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_USER_EMAIL, userEmail);
        editor.commit(); // Use commit() for immediate write
    }
}

