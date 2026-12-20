package com.example.medireminder;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        // Action depuis la notification
        if ("ACTION_MARQUER_PIS".equals(action)) {
            int medId = intent.getIntExtra("medId", -1);
            if (medId != -1) {
                new Thread(() -> {
                    try {
                        MedicamentRepository repo = new MedicamentRepository(context);
                        Medicament med = repo.getById(medId);
                        if (med != null) {
                            med.setPris(true);
                            repo.update(med);
                        }
                        NotificationManager manager =
                                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                        if (manager != null) manager.cancel(medId);
                    } catch (Exception e) {
                        Log.e("TEST_ROOM", "Erreur action pris", e);
                    }
                }).start();
            }
            return;
        }

        // Alarme normale
        int medId = intent.getIntExtra("medId", 0);
        String nom = intent.getStringExtra("nom");
        String dosage = intent.getStringExtra("dosage");
        String heure = intent.getStringExtra("heure");

        NotificationHelper.showNotification(context, medId, nom, dosage, heure);
    }
}