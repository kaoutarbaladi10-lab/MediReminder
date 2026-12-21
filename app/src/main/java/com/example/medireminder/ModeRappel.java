package com.example.medireminder;

import android.content.Context;
import android.content.SharedPreferences;

public class ModeRappel {

    private static final String PREF_NAME = "medireminder_prefs";
    private static final String KEY_MODE = "mode_rappel";

    public static final String MODE_NOTIFICATION = "notification";
    public static final String MODE_ALARME = "alarme";

    public static String getMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_MODE, MODE_NOTIFICATION); // Par défaut : notification
    }

    public static void setMode(Context context, String mode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_MODE, mode).apply();
    }

    public static boolean isAlarme(Context context) {
        return MODE_ALARME.equals(getMode(context));
    }
}