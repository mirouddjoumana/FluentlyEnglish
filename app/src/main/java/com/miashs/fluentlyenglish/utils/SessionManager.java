package com.miashs.fluentlyenglish.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "fluently_session";
    private static final String KEY_LEARNER_ID = "learner_id";
    private static final String KEY_LOGGED_IN = "logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }


    public void saveSession(int learnerId) {
        if (learnerId <= 0) {
            clearSessionKeys();
            return;
        }
        prefs.edit()
                .putInt(KEY_LEARNER_ID, learnerId)
                .putBoolean(KEY_LOGGED_IN, true)
                .apply();
    }

    public void saveLearnerId(int learnerId) {
        saveSession(learnerId);
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false)
                && prefs.getInt(KEY_LEARNER_ID, -1) > 0;
    }

    public boolean hasValidSessionData() {
        return isLoggedIn();
    }

    public int getLearnerId() {
        if (!prefs.getBoolean(KEY_LOGGED_IN, false)) return -1;
        int id = prefs.getInt(KEY_LEARNER_ID, -1);
        return id > 0 ? id : -1;
    }

    public void logout() {
        clearSessionKeys();
    }

    private void clearSessionKeys() {
        prefs.edit()
                .remove(KEY_LEARNER_ID)
                .remove(KEY_LOGGED_IN)
                .apply();
    }
}