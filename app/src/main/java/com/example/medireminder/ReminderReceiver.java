package com.example.medireminder;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if ("ACTION_MARQUER_PIS".equals(action)) {
            int medId = intent.getIntExtra("medId", -1);
            if (medId != -1) {
                new Thread(() -> {
                    try {
                        MedicamentRepository repo = new MedicamentRepository(context);
                        Medicament med = repo.getById(medId);
                        if (med != null && !med.isPris()) {
                            int nouveauStock = Math.max(0, med.getStock() - 1);
                            med.setPris(true);
                            med.setStock(nouveauStock);
                            repo.update(med);

                            // Mettre à jour le stock sur toutes les lignes du même médicament
                            repo.updateStockParGroupe(med.getNom(), med.getDosage(), med.getFrequence(), nouveauStock);

                            Intent refresh = new Intent("com.example.medireminder.REFRESH_UI");
                            refresh.setPackage(context.getPackageName());
                            context.sendBroadcast(refresh);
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

        int medId = intent.getIntExtra("medId", 0);
        String nom = intent.getStringExtra("nom");
        String dosage = intent.getStringExtra("dosage");
        String heure = intent.getStringExtra("heure");
        boolean isReport = intent.getBooleanExtra("isReport", false);

        new Thread(() -> {
            try {
                MedicamentRepository repo = new MedicamentRepository(context);
                Medicament med = repo.getById(medId);
                if (med == null) {
                    ReminderScheduler.cancel(context, medId);
                    return;
                }

                // Si le médicament est déjà pris → on ne notifie plus
                if (med.isPris()) {
                    Log.d("TEST_ROOM", "Déjà pris, on arrête");
                    return;
                }

                String dateFin = med.getDateFin();
                String aujourdhui = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(new Date());

                if (dateFin != null && !dateFin.isEmpty() && dateFin.compareTo(aujourdhui) < 0) {
                    repo.delete(med);
                    ReminderScheduler.cancel(context, medId);
                    Intent refresh = new Intent("com.example.medireminder.REFRESH_UI");
                    refresh.setPackage(context.getPackageName());
                    context.sendBroadcast(refresh);
                    return;
                }

                // Afficher la notification ou l'alarme
                if (ModeRappel.isAlarme(context)) {
                    Intent serviceIntent = new Intent(context, AlarmService.class);
                    serviceIntent.putExtra("medId", medId);
                    serviceIntent.putExtra("nom", nom);
                    serviceIntent.putExtra("dosage", dosage);
                    serviceIntent.putExtra("heure", heure);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent);
                    } else {
                        context.startService(serviceIntent);
                    }
                } else {
                    NotificationHelper.showNotification(context, medId, nom, dosage, heure);
                }

                // Si c'est l'alarme normale (pas un report) → replanifier pour le lendemain
                if (!isReport) {
                    ReminderScheduler.schedule(context, medId, nom, dosage, heure);
                }

                // (tant que le médicament n'est pas marqué pris)
                int snooze = new PreferencesHelper(context).getSnoozeMinutes();
                ReminderScheduler.reporter(context, medId, nom, dosage, heure, snooze);
                Log.d("TEST_ROOM", "Rappel auto programmé dans " + snooze + " min");

            } catch (Exception e) {
                Log.e("TEST_ROOM", "Erreur receiver", e);
            }
        }).start();
    }
}