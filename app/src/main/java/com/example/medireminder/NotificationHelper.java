package com.example.medireminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class NotificationHelper {

    public static final String CHANNEL_ID = "med_reminder_channel";

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Rappels de médicaments",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications pour les prises de médicaments");
            channel.enableVibration(true);
            channel.enableLights(true);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    public static void showNotification(Context context, int medId, String nom, String dosage, String heure) {
        createChannel(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context, medId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Action "Marquer comme pris"
        Intent actionIntent = new Intent(context, ReminderReceiver.class);
        actionIntent.setAction("ACTION_MARQUER_PIS");
        actionIntent.putExtra("medId", medId);
        PendingIntent actionPending = PendingIntent.getBroadcast(
                context, medId + 10000, actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("💊 Rappel de médicament")
                .setContentText(nom + " (" + dosage + ") à " + heure)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setOngoing(true) // <-- AJOUT : notification persistante tant que non traitée
                .setVibrate(new long[]{0, 500, 250, 500})
                .setContentIntent(contentIntent)
                .addAction(android.R.drawable.ic_menu_edit, "Marquer comme pris", actionPending);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(medId, builder.build());
        }
    }

    public static void showAlarmNotification(Context context, int medId, String nom, String dosage, String heure) {
        createChannel(context);

        Intent alarmIntent = new Intent(context, AlarmActivity.class);
        alarmIntent.putExtra("medId", medId);
        alarmIntent.putExtra("nom", nom);
        alarmIntent.putExtra("dosage", dosage);
        alarmIntent.putExtra("heure", heure);
        alarmIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent fullScreenPending = PendingIntent.getActivity(
                context, medId, alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("⏰ Alarme médicament")
                .setContentText(nom + " (" + dosage + ") à " + heure)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setFullScreenIntent(fullScreenPending, true)
                .setContentIntent(fullScreenPending);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(medId + 20000, builder.build());
        }
    }
}