package com.example.medireminder;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesHelper {

    private static final String PREFS_NAME = "medireminder_prefs";
    private static final String KEY_SEUIL = "seuil_alerte";
    private static final String KEY_SNOOZE = "snooze_minutes";
    private static final String KEY_SOMBRE = "mode_sombre";

    private final SharedPreferences prefs;

    public PreferencesHelper(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // 🔔 Seuil d'alerte (défaut 5)
    public int getSeuilAlerte() {
        return prefs.getInt(KEY_SEUIL, 5);
    }

    public void setSeuilAlerte(int seuil) {
        prefs.edit().putInt(KEY_SEUIL, seuil).apply();
    }

    // ⏱️ Snooze (défaut 5 minutes)
    public int getSnoozeMinutes() {
        return prefs.getInt(KEY_SNOOZE, 5);
    }

    public void setSnoozeMinutes(int minutes) {
        prefs.edit().putInt(KEY_SNOOZE, minutes).apply();
    }

    // 🌙 Mode sombre (défaut false)
    public boolean isModeSombre() {
        return prefs.getBoolean(KEY_SOMBRE, false);
    }

    public void setModeSombre(boolean sombre) {
        prefs.edit().putBoolean(KEY_SOMBRE, sombre).apply();
    }
}