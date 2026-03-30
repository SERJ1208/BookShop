package com.example.bookshop.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFS = "bookshop_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_IS_ADMIN = "is_admin";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveSession(long userId, boolean isAdmin) {
        preferences.edit()
                .putLong(KEY_USER_ID, userId)
                .putBoolean(KEY_IS_ADMIN, isAdmin)
                .apply();
    }

    public long getUserId() {
        return preferences.getLong(KEY_USER_ID, -1L);
    }

    public boolean isAdmin() {
        return preferences.getBoolean(KEY_IS_ADMIN, false);
    }

    public boolean isLoggedIn() {
        return getUserId() != -1L;
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
