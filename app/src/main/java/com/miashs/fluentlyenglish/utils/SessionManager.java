package com.miashs.fluentlyenglish.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "fluently_session";
    private static final String KEY_ID = "learner_id";
    private static final String KEY_LOGGED = "logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(int learnerId) {
        prefs.edit()
                .putInt(KEY_ID, learnerId)
                .putBoolean(KEY_LOGGED, true)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED, false);
    }

    public int getLearnerId() {
        return prefs.getInt(KEY_ID, -1);
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
