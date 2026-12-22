package com.example.medireminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import java.util.Calendar;

public class ReminderScheduler {

    public static void schedule(Context context, int medId, String nom, String dosage, String heure) {
        try {
            String[] parts = heure.split(":");
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, h);
            calendar.set(Calendar.MINUTE, m);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.putExtra("medId", medId);
            intent.putExtra("nom", nom);
            intent.putExtra("dosage", dosage);
            intent.putExtra("heure", heure);
            intent.putExtra("isReport", false);

            PendingIntent pending = PendingIntent.getBroadcast(
                    context, medId, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            planifier(context, calendar.getTimeInMillis(), pending);
            Log.d("TEST_ROOM", "Alarme planifiée id=" + medId + " à " + heure);
        } catch (Exception e) {
            Log.e("TEST_ROOM", "Erreur planification", e);
        }
    }

    public static void cancel(Context context, int medId) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(
                context, medId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) alarmManager.cancel(pending);

        // Annule aussi un éventuel report en cours
        PendingIntent pendingReport = PendingIntent.getBroadcast(
                context, medId + 5000, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        if (alarmManager != null) alarmManager.cancel(pendingReport);
    }

    public static void reporter(Context context, int medId, String nom, String dosage, String heure, int minutes) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.MINUTE, minutes);

            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.putExtra("medId", medId);
            intent.putExtra("nom", nom);
            intent.putExtra("dosage", dosage);
            intent.putExtra("heure", heure);
            // Marqueur important : ce receiver est un report, donc il ne doit PAS replanifier l'alarme normale
            intent.putExtra("isReport", true);

            PendingIntent pending = PendingIntent.getBroadcast(
                    context, medId + 5000, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            planifier(context, calendar.getTimeInMillis(), pending);
            Log.d("TEST_ROOM", "Report alarme id=" + medId + " dans " + minutes + " min");
        } catch (Exception e) {
            Log.e("TEST_ROOM", "Erreur report", e);
        }
    }

    private static void planifier(Context context, long triggerAtMillis, PendingIntent pending) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending);
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending);
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending);
        }
    }
}