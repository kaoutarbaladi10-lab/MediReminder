package com.example.medireminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            new Thread(() -> {
                try {
                    MedicamentRepository repo = new MedicamentRepository(context);
                    List<Medicament> tous = repo.getAll();
                    for (Medicament m : tous) {
                        ReminderScheduler.schedule(context, m.getId(),
                                m.getNom(), m.getDosage(), m.getHeureRappel());
                    }
                    Log.d("TEST_ROOM", "Alarmes reprogrammées après boot : " + tous.size());
                } catch (Exception e) {
                    Log.e("TEST_ROOM", "Erreur boot receiver", e);
                }
            }).start();
        }
    }
}