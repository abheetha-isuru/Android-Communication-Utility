package com.example.mobileappdevelopment;

import android.content.SharedPreferences;
import android.content.Context;
import java.util.HashSet;
import java.util.Set;

public class UnreadTracker {
    private static final String PREF_NAME = "unread_tracker";
    private static final String KEY_UNREAD = "unread_threads";
    private SharedPreferences prefs;

    public UnreadTracker(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void markAsRead(long threadId) {
        Set<String> unreadSet = new HashSet<>(prefs.getStringSet(KEY_UNREAD, new HashSet<>()));
        unreadSet.remove(String.valueOf(threadId));
        prefs.edit().putStringSet(KEY_UNREAD, unreadSet).apply();
    }

    public void markAsUnread(long threadId) {
        Set<String> unreadSet = new HashSet<>(prefs.getStringSet(KEY_UNREAD, new HashSet<>()));
        unreadSet.add(String.valueOf(threadId));
        prefs.edit().putStringSet(KEY_UNREAD, unreadSet).apply();
    }

    public boolean isUnread(long threadId) {
        Set<String> unreadSet = prefs.getStringSet(KEY_UNREAD, new HashSet<>());
        return unreadSet.contains(String.valueOf(threadId));
    }

    public void clearAll() {
        prefs.edit().clear().apply();
    }
}